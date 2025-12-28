package com.dodayum.service;

import com.dodayum.model.request.ChatRequest;

/**
 * RAG（检索增强生成）服务接口
 */
public interface RagService {

    /**
     * RAG聊天 - 基于向量搜索的智能问答
     */
    String ragChat(ChatRequest request);

}
