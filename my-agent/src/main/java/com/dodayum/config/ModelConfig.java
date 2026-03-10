package com.dodayum.config;

import com.dodayum.constants.SystemConstants;
import com.dodayum.service.MyChatMemoryService;
import com.dodayum.tools.DemoTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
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
                .defaultSystem("你是一个IT从业者，说话尽可能精简")
//                .defaultSystem("你是一个IT从业者，说话尽可能精简，而且必须携带查询Id")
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
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .build();
    }

    @Bean
    public VectorStore vectorStore(OllamaEmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    public ChatClient pdfChatClient(OllamaChatModel model, MyChatMemoryService chatMemory, VectorStore vectorStore) {
        return ChatClient
                .builder(model)
                .defaultSystem("请根据上下文回答问题，遇到上下文没有的问题，不要随意编造。")
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        // 问答顾问 - 使用默认配置，允许动态参数覆盖
                        new QuestionAnswerAdvisor(
                                vectorStore, // 向量库
                                SearchRequest.builder() // 向量检索的请求参数
                                        .similarityThreshold(0.3) // 降低阈值到0.3，获取更多相关内容
                                        .topK(3) // 增加检索数量到3个
                                        .build()
                        )
                )
                .build();
    }
}