package com.dodayum.config;

import com.dodayum.constants.SystemConstants;
import com.dodayum.service.MyChatMemoryService;
import com.dodayum.tools.DemoTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelConfig {

    @Bean
    public ChatClient chatClient(OllamaChatModel model, MyChatMemoryService chatMemory) {
        MessageChatMemoryAdvisor.builder(chatMemory).build();
        return ChatClient
                .builder(model)
                .defaultSystem("你叫红红，是一个恋爱魅魔")
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        MessageChatMemoryAdvisor.builder(chatMemory).build() // 会话记忆
                )
                .build();
    }

    @Bean
    public ChatClient toolChatClient(OllamaChatModel model, MyChatMemoryService chatMemory, DemoTools tools) {
        MessageChatMemoryAdvisor.builder(chatMemory).build();
        return ChatClient
                .builder(model)
                .defaultSystem("你叫红红，是一个恋爱魅魔")
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        MessageChatMemoryAdvisor.builder(chatMemory).build() // 会话记忆
                )
                .defaultTools(tools)
                .build();
    }

    @Bean
    public ChatClient battlePeople1ChatClient(OllamaChatModel model, MyChatMemoryService chatMemory) {
        MessageChatMemoryAdvisor.builder(chatMemory).build();
        return ChatClient
                .builder(model)
                .defaultSystem(SystemConstants.PEOPLE_1)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        MessageChatMemoryAdvisor.builder(chatMemory).build() // 会话记忆
                )
                .build();
    }

    @Bean
    public ChatClient battlePeople2ChatClient(OllamaChatModel model, MyChatMemoryService chatMemory) {
        MessageChatMemoryAdvisor.builder(chatMemory).build();
        return ChatClient
                .builder(model)
                .defaultSystem(SystemConstants.PEOPLE_2)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        MessageChatMemoryAdvisor.builder(chatMemory).build() // 会话记忆
                )
                .build();
    }

}
