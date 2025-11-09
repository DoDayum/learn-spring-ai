package com.dodayum.controller;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 02-提示词项目
 * <br>其实和常规对话一样
 */
@RestController
@RequestMapping("/ai")
public class GameController {

    @Resource(name = "gameChatClient")
    private ChatClient gameChatClient;

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    /**
     * 流式调用
     * <br>默认没有编码
     */
    @RequestMapping(value = "/game", produces = "text/html;charset=utf-8")
    public Flux<String> chat(@RequestParam("prompt") String prompt, @RequestParam(value = "chatId",required = false) String chatId) {
        System.out.println(apiKey);

        // 保存会话id
//        chatHistoryRepository.save("chat",chatId);

        // 请求
        return gameChatClient
                .prompt() // 提示词
                .user(prompt) // 用户提示词
                .advisors(advisorSpec -> advisorSpec.param(AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)) // 用户会话记忆
                .stream() // 阻塞调用
                .content();
    }

}
