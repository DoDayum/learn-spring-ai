package com.dodayum.repository;

import org.springframework.ai.chat.messages.Message;

import java.util.List;

/**
 * 记录对话历史
 */
public interface ChatHistoryRepository {

    void save(String type, String chatId);

    List<String> getChatIds(String type);

    List<Message> getChatMessage(String type, String chatId);
}
