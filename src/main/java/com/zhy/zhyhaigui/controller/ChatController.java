
package com.zhy.zhyhaigui.controller;

import org.springframework.web.bind.annotation.RestController;


/**
 * @author <a href="mailto:chenxilzx1@gmail.com">theonefx</a>
 */
import com.zhy.zhyhaigui.service.ChatService;
import com.zhy.zhyhaigui.mapper.ChatRoom;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * 聊天控制器
 * 提供AI对话和会话列表查询的HTTP接口
 */
@RestController
@RequestMapping("/chat")  // 统一接口前缀，避免根路径冲突

public class ChatController {

    // 注入ChatService实现类（Spring会自动装配）
    @Resource
    private ChatService chatService;

    /**
     * 和AI对话的接口
     * 请求方式：POST
     * 请求路径：/chat/ai
     * 请求参数：roomId（会话ID）、message（用户消息）
     * 返回值：AI的回复消息
     */
    @PostMapping("/ai")
    public String doChat(
            @RequestParam("roomId") long roomId,  // 从请求参数获取会话ID
            @RequestParam("message") String message) {  // 从请求参数获取用户消息
            // 调用service层的对话方法
            return  chatService.doChat(roomId, message);

    }

    /**
     * 获取会话列表的接口
     * 请求方式：GET
     * 请求路径：/chat/rooms
     * 返回值：所有会话列表
     */
    @GetMapping("/rooms")
    public ResponseEntity<?> getChatRoomList() {
        try {
            // 调用service层获取会话列表
            List<ChatRoom> roomList = chatService.getChatRoomList();
            // 构造统一返回格式
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("msg", "success");
            result.put("data", roomList);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            // 异常处理
            Map<String, Object> error = new HashMap<>();
            error.put("code", 500);
            error.put("msg", "获取会话列表失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
