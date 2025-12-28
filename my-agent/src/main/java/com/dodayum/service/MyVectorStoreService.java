package com.dodayum.service;

import org.springframework.ai.vectorstore.VectorStore;

/**
 * 完全自主实现的向量存储服务接口
 * 继承 Spring AI 的 VectorStore 接口
 */
public interface MyVectorStoreService extends VectorStore {

    /**
     * 获取当前存储的文档总数
     */
    int getDocumentCount();
    
    /**
     * 清空所有文档
     */
    void clearAllDocuments();
}
