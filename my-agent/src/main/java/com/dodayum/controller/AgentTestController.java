package com.dodayum.controller;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/agent/test")
public class AgentTestController {

    @Resource
    private ChatClient chatClient;

    @GetMapping("/demo")
    public String demo() {
        return chatClient.prompt().user("介绍一下你自己").call().content();
    }
}
