package com.dodayum.service;

import com.dodayum.mapper.AgentMessage;
import lombok.NonNull;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

/**
 * 会话管理系统 - 支持对话回顾功能
 */
public interface AgentMessageService {

    /**
     * 根据会话id查询消息列表
     * @param conversationId {@link String} 会话id
     * @return {@link List<Message>} 消息列表，按时间顺序排序
     */
    List<Message> getByConversationId(String conversationId);

    /**
     * 添加会话记录（基本版）
     * @param conversationId {@link String} 会话id
     * @param messages {@link List<Message>} 会话记录
     */
    void add(String conversationId, List<Message> messages);

    /**
     * 增强版的消息添加方法，支持更多字段
     * @param conversationId 会话ID
     * @param messages 消息列表
     * @param userId 用户ID
     * @param source 消息来源
     * @param status 消息状态
     */
    void addWithDetails(String conversationId, List<Message> messages, String userId, String source, String status);

    /**
     * 删除会话记录
     * @param conversationId {@link String} 会话id
     */
    void clearByConversationId(@NonNull String conversationId);

    /**
     * 获取用户的所有对话列表
     * @param userId 用户ID
     * @return 会话ID列表，按最新消息时间倒序排列
     */
    List<String> getUserConversations(String userId);

    /**
     * 获取会话的基本信息（用于对话回顾列表显示）
     * @param conversationId 会话ID
     * @return 会话的最新消息和时间
     */
    AgentMessage getConversationInfo(String conversationId);
}
