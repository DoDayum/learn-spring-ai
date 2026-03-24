package com.dodayum.config;

import com.dodayum.constants.SystemConstants;
import com.dodayum.service.MyChatMemoryService;
import com.dodayum.tools.SystemTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelConfig {

    @Bean(name = "chatClient")
    public ChatClient chatClient(OllamaChatModel model, MyChatMemoryService chatMemory, SystemTools tools) {
        return ChatClient.builder(model)
                .defaultSystem(SystemConstants.DEFAULT_PEOPLE)
                .defaultTools(tools)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        MessageChatMemoryAdvisor.builder(chatMemory).build() // 会话记忆
                ).build();
    }

    // informationCompression
    @Bean(name = "informationCompression")
    public ChatClient informationCompression(OllamaChatModel model) {
        return ChatClient.builder(model)
                .defaultSystem(SystemConstants.INFORMATION_COMPRESSION)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor()// 配置日志advisor
                ).build();
    }


}