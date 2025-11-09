package com.dodayum.controller;

import com.dodayum.repository.ChatHistoryRepository;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 03- 客服对话
 * 用了functions
 */
@RestController
@RequestMapping("/ai")
public class CustomerServiceController {

    @Resource(name = "serviceChatClient")
    private ChatClient serviceChatClient;

    @Resource
    private ChatHistoryRepository chatHistoryRepository;


    /**
     * 流式调用
     * <br>默认没有编码
     */
    @RequestMapping(value = "/service", produces = "text/html;charset=utf-8")
    public Flux<String> service(@RequestParam("prompt") String prompt, @RequestParam(value = "chatId",required = false) String chatId) {

        // 保存会话id
        chatHistoryRepository.save("service",chatId);

        // 请求
        return serviceChatClient
                .prompt() // 提示词
                .user(prompt) // 用户提示词
                .advisors(advisorSpec -> advisorSpec.param(AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)) // 用户会话记忆
                .stream() // 阻塞调用
                .content();
    }


}
