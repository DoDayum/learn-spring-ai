package com.dodayum.config;

import com.dodayum.constants.SystemPrompt;
import com.dodayum.service.MyChatMemoryService;
import com.dodayum.tools.SystemTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelConfig {

    @Bean(name = "chatClient")
    public ChatClient chatClient(OllamaChatModel model, MyChatMemoryService chatMemory, SystemTools tools) {
        return ChatClient.builder(model)
                .defaultSystem(SystemPrompt.DEFAULT_PEOPLE)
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
                .defaultSystem(SystemPrompt.INFORMATION_COMPRESSION)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor()// 配置日志advisor
                ).build();
    }

    @Bean
    public VectorStore vectorStore(OllamaEmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    public ChatClient ragChatClient(OllamaChatModel model, MyChatMemoryService chatMemory, VectorStore vectorStore) {
        return ChatClient.builder(model)
                .defaultSystem("请根据上下文回答问题，遇到上下文没有的问题，不要随意编造。")
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .searchRequest(SearchRequest.builder()
                                        .similarityThreshold(0.6)
                                        .topK(1)
                                        .build()
                                ).build()
                ).build();
    }

}