package com.dodayum.config;

import com.dodayum.constants.SystemConstants;
import com.dodayum.service.MyChatMemoryService;
import com.dodayum.service.MyVectorStoreService;
import com.dodayum.tools.DemoTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelConfig {

    @Bean
    public ChatClient chatClient(OllamaChatModel model, MyChatMemoryService chatMemory) {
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
        return ChatClient
                .builder(model)
                .defaultSystem(SystemConstants.PEOPLE_2)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        MessageChatMemoryAdvisor.builder(chatMemory).build() // 会话记忆
                )
                .build();
    }

//    @Bean
//    public VectorStore vectorStore(MyVectorStoreService myVectorStoreService) {
//        return myVectorStoreService;
//    }

    @Bean
    public ChatClient ragChatClient(OllamaChatModel model, MyChatMemoryService chatMemory, MyVectorStoreService myVectorStoreService) {
        QuestionAnswerAdvisor questionAnswerAdvisor = new QuestionAnswerAdvisor(
                myVectorStoreService, // 向量库
                SearchRequest.builder() // 向量检索的请求参数
                        .similarityThreshold(0.6) // 低于0.6的不要
                        .topK(2) // 获取相识度最高的前两个
                        .build()
        );
        return ChatClient
                .builder(model)
                .defaultSystem("请根据上下文回答问题，遇到上下文没有的问题，不要随意编造。每次回复不可以超过100字")
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        questionAnswerAdvisor
                ).build();
    }

}