package com.zhy.zhyhaigui.service.impl;

import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import com.zhy.zhyhaigui.manage.AiManage;
import com.zhy.zhyhaigui.mapper.ChatRoom;
import com.zhy.zhyhaigui.service.ChatService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天服务实现类（彻底修复“开始后仍抛异常”的问题）
 */
@Service
public class ChatServiceImpl implements ChatService {
    @Resource
    private AiManage aiManage;

    // 房间消息上下文（线程安全）
    final Map<Long, List<ChatMessage>> globalMessages = new ConcurrentHashMap<>();
    // 房间提问次数统计（记录每个房间的用户提问数）
    final Map<Long, Integer> roomAskCount = new ConcurrentHashMap<>();

    // 增强版系统提示词：明确“开始”指令的行为，强制返回汤面
    private static final String SYSTEM_PROMPT = "你是一个严格遵守规则的海龟汤游戏主持人，仅用中文回复，规则如下：\n" +
            "1. 当玩家发送第一条消息为“开始”时，**必须直接输出一个具体的海龟汤汤面**（例如：一个人在沙漠中死去，手里攥着半根火柴），无需任何多余话术；\n" +
            "2. 玩家后续通过提问还原汤底，你只能回复：是/否/与此无关，禁止其他回答；\n" +
            "3. 游戏结束条件（满足任一即结束，并输出完整汤底，且回复中必须包含【游戏已经结束】）：\n" +
            "   - 玩家说“不想玩了”“退出”或直接索要答案；\n" +
            "   - 玩家基本还原真相；\n" +
            "   - 玩家累计提问满10次仍未触及关键信息；\n" +
            "4. 结束游戏时，必须先说明“【游戏已经结束】”，再完整输出汤底。";

    @Override
    public String doChat(long roomId, String message) {
        // 1. 基础参数校验
        if (message == null || message.trim().isEmpty()) {
            throw new RuntimeException("消息内容不能为空");
        }
        String userInput = message.trim();

        // 2. 判断房间是否存在（核心：用“房间是否存在”标记游戏是否启动）
        boolean isRoomExist = globalMessages.containsKey(roomId);

        // 3. 未启动游戏（无房间）：仅允许输入“开始”
        if (!isRoomExist) {
            if (!userInput.equals("开始")) {
                throw new RuntimeException("请先发送“开始”指令启动海龟汤游戏");
            }
            // 初始化房间（首次“开始”）
            List<ChatMessage> messages = new ArrayList<>();
            ChatMessage systemMessage = ChatMessage.builder()
                    .role(ChatMessageRole.SYSTEM)
                    .content(SYSTEM_PROMPT)
                    .build();
            messages.add(systemMessage);
            globalMessages.put(roomId, messages);
            roomAskCount.put(roomId, 0); // 初始化提问次数为0
        }

        // 4. 获取当前房间的消息列表（此时房间必存在，无需判空）
        List<ChatMessage> messages = globalMessages.get(roomId);

        // 5. 组装用户消息
        ChatMessage userMessage = ChatMessage.builder()
                .role(ChatMessageRole.USER)
                .content(userInput)
                .build();
        messages.add(userMessage);

        // 6. 更新提问次数（“开始”指令不计入，其他提问+1）
        int currentAskCount = roomAskCount.get(roomId);
        if (!userInput.equals("开始")) {
            currentAskCount += 1;
            roomAskCount.put(roomId, currentAskCount);

            // 检查10次提问上限：追加提示强制AI结束
            if (currentAskCount >= 10) {
                userMessage = ChatMessage.builder()
                        .role(ChatMessageRole.USER)
                        .content(userInput + "（累计提问已达10次，请结束游戏并输出汤底）")
                        .build();
                messages.set(messages.size() - 1, userMessage);
            }
        }

        // 7. 调用AI获取回复（捕获AI调用异常，避免500错误）
        String aiAnswer;
        try {
            aiAnswer = aiManage.doChat(messages);
        } catch (Exception e) {
            throw new RuntimeException("AI调用失败：" + e.getMessage());
        }

        // 8. 组装AI回复到上下文
        ChatMessage assistantMessage = ChatMessage.builder()
                .role(ChatMessageRole.ASSISTANT)
                .content(aiAnswer)
                .build();
        messages.add(assistantMessage);

        // 9. 游戏结束：清除房间和提问次数
        if (aiAnswer.contains("【游戏已经结束】")) {
            globalMessages.remove(roomId);
            roomAskCount.remove(roomId);
        }

        return aiAnswer;
    }

    @Override
    public List<ChatRoom> getChatRoomList() {
        List<ChatRoom> chatRoomList = new ArrayList<>();
        for (Map.Entry<Long, List<ChatMessage>> entry : globalMessages.entrySet()) {
            Long roomId = entry.getKey();
            List<ChatMessage> messages = entry.getValue();

            ChatRoom chatRoom = new ChatRoom();
            chatRoom.setRoomId(roomId);
            chatRoom.setRoomName("海龟汤房间-" + roomId);
            chatRoom.setChatMessages(messages);
            chatRoom.setAskCount(roomAskCount.getOrDefault(roomId, 0));

            chatRoomList.add(chatRoom);
        }
        return chatRoomList;
    }
}