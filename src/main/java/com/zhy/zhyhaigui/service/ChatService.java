package com.zhy.zhyhaigui.service;
import com.zhy.zhyhaigui.mapper.ChatRoom;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * 聊天服务
 */
public interface ChatService {
    /**
     * 和AI对话
     * @param message
     * @return
     */
    String doChat(long roomId,String message);
    /**
     * 获取会话列表
     */
    List<ChatRoom> getChatRoomList();
}
