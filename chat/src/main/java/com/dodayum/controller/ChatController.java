package com.dodayum.controller;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor;
import org.springframework.web.bind.annotation.*;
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
     * <br>默认没有编码1761831273096 1761831322233
     */
    @RequestMapping(value = "/chat", produces = "text/html;charset=utf-8")
    public Flux<String> chat(@RequestParam("prompt") String prompt, @RequestParam(value = "chatId",required = false) String chatId) {
        return client
                .prompt() // 提示词
                .user(prompt) // 用户提示词
                .advisors(advisorSpec -> advisorSpec.param(AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)) // 用户会话记忆
                .stream() // 阻塞调用
                .content();
    }


}
