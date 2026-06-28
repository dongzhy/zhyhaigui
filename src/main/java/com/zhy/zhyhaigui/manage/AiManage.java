package com.zhy.zhyhaigui.manage;

import cn.hutool.core.collection.CollUtil;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionChoice;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionRequest;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import com.volcengine.ark.runtime.service.ArkService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
@Component
public class AiManage {
    //Ai调用客户端
    @Resource
    private ArkService arkService;
    /**
     * AI默认模型
     */
    private String Default_Model="ep-20260220204100-gczmf";

    /**
     * 聊天只允许传入系统预设和用户预设
     * @param systemPrompt
     * @param usePrompt
     * @return
     */

    public String doChat(String systemPrompt,String usePrompt){
        final List messages = new ArrayList<>();
        final ChatMessage systemMessage = ChatMessage.builder().role(ChatMessageRole.SYSTEM).content(systemPrompt).build();
        final ChatMessage userMessage = ChatMessage.builder().role(ChatMessageRole.USER).content(usePrompt).build();
        messages.add(systemMessage);
        messages.add(userMessage);
        return doChat(messages);

    }

    /**
     * 更通用方法
     * @param messages
     * @return
     */

    public String doChat(List<ChatMessage> messages){
        //单次调用

        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                // 指定您创建的方舟推理接入点 ID，此处已帮您修改为您的推理接入点 ID
                .model(Default_Model)
                .messages(messages)
                .build();

        List<ChatCompletionChoice> choices = arkService.createChatCompletion(chatCompletionRequest)
                .getChoices();
        if (CollUtil.isEmpty(choices)) {
            throw new RuntimeException("ai无返回任何内容");
        }
        String content = (String)choices.get(0).getMessage().getContent();
        System.out.println("Ai返回内容："+content);
        return content;
    }
}
