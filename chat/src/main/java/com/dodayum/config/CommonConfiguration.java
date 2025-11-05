package com.dodayum.config;

import com.dodayum.constants.SystemConstants;
import com.dodayum.tools.CourseTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommonConfiguration {

    /**
     * 自定义存储方案
     *
     * @return {@link ChatMemory} 这是个接口，可以进行自定义
     */
    @Bean
    public ChatMemory chatMemory() {
        return new InMemoryChatMemory();
    }

    /**
     * 对话
     * 用的千问
     */
    @Bean(name = "chatClient")
    public ChatClient chatClient(OllamaChatModel model, ChatMemory chatMemory) {
        return ChatClient
                .builder(model)
                .defaultSystem("你是一名软件工程师") // 设置system
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        new MessageChatMemoryAdvisor(chatMemory) // 会话记忆
                )
                .build();
    }

    /**
     * 哄哄机器人（提示词功能）
     * 用的千问，但用的是openApi接口
     */
    @Bean(name = "gameChatClient")
    public ChatClient gameChatClient(OpenAiChatModel model, ChatMemory chatMemory) {
        return ChatClient
                .builder(model)
                .defaultSystem(SystemConstants.GAME_SYSTEM_PROMPT) // 设置提示词
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        new MessageChatMemoryAdvisor(chatMemory) // 会话记忆
                )
                .build();
    }

    /**
     * 客服
     * 用了工具类，用functions
     */
    @Bean(name = "serviceChatClient")
    public ChatClient serviceChatClient(OpenAiChatModel model, ChatMemory chatMemory, CourseTools courseTools) {
        return ChatClient
                .builder(model)
                .defaultSystem(SystemConstants.SERVICE_SYSTEM_PROMPT) // 设置提示词
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        new MessageChatMemoryAdvisor(chatMemory) // 会话记忆
                )
                .defaultTools(courseTools)
                .build();
    }

}
