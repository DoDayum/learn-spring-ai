package com.dodayum.controller;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class ChatController {

    @Resource
    private ChatClient client;

    /**
     * 阻塞调用
     */
    @GetMapping("/chat/call")
    public String chatCall(@RequestParam("prompt") String prompt) {
        return client
                .prompt() // 提示词
                .user(prompt) // 用户提示词
                .call() // 阻塞调用
                .content();
    }

    /**
     * 流式调用
     * <br>默认没有编码
     */
    @GetMapping(value = "/chat/stream",produces = "text/html;charset=utf-8")
    public Flux<String> chatStream(@RequestParam("prompt") String prompt) {
        return client
                .prompt() // 提示词
                .user(prompt) // 用户提示词
                .stream() // 阻塞调用
                .content();
    }

}
