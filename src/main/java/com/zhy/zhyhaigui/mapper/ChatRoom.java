package com.zhy.zhyhaigui.mapper;

import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import lombok.Data;

import java.util.List;

/**
 * 聊天室
 */
@Data
public class ChatRoom {
    private Long roomId;
    private String roomName;
    private List<ChatMessage> chatMessages;
    private int AskCount;

}
