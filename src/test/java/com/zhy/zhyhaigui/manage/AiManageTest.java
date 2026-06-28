package com.zhy.zhyhaigui.manage;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest
class AiManageTest {
    @Resource
    private AiManage aiManage;

    @Test
    void doChat() {
        String systemPrompt ="你是一位程序员大佬";
        String userPrompt ="帮我写个java程序";
        String answer = aiManage.doChat(systemPrompt,userPrompt);
        System.out.println(answer);
    }
}