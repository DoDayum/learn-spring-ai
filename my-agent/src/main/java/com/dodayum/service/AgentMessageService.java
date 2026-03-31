package com.dodayum.service;

import lombok.NonNull;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

/**
 * 会话管理系统
 */
public interface AgentMessageService {

    /**
     * 根据会话id查询消息列表
     *
     * @param conversationId {@link String} 会话id
     * @return {@link List<Message>} 消息列表，按时间顺序排序
     */
    List<Message> getByConversationId(String conversationId);

    /**
     * 添加会话记录（基本版）
     *
     * @param conversationId {@link String} 会话id
     * @param messages       {@link List<Message>} 会话记录
     */
    void add(String conversationId, List<Message> messages);

    /**
     * 删除会话记录
     *
     * @param conversationId {@link String} 会话id
     */
    void clearByConversationId(@NonNull String conversationId);

}
