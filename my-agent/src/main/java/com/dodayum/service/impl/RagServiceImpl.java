package com.dodayum.service.impl;

import com.dodayum.model.request.ChatRequest;
import com.dodayum.service.RagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

/**
 * RAG（检索增强生成）服务实现
 */
@Slf4j
@Service
public class RagServiceImpl implements RagService {

    private final ChatClient ragChatClient;
    private final VectorStore vectorStore;

    public RagServiceImpl(ChatClient ragChatClient, VectorStore vectorStore) {
        this.ragChatClient = ragChatClient;
        this.vectorStore = vectorStore;
    }

    @Override
    public String ragChat(ChatRequest request) {
        try {
            log.info("RAG聊天请求: {}", request.getText());
            
            // 使用已经配置了QuestionAnswerAdvisor的ChatClient进行RAG对话
            String response = ragChatClient.prompt()
                    .user(request.getText())
                    .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, "rag-demo"))
                    .call()
                    .content();
            
            log.info("RAG回答: {}", response);
            return response;
            
        } catch (Exception e) {
            log.error("RAG聊天时发生错误", e);
            throw new RuntimeException("RAG对话失败", e);
        }
    }

}
