package com.dodayum.repository;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class InMemoryChatHistoryRepository implements ChatHistoryRepository {

    /**
     * key:type,value:chatIds
     */
    private final Map<String, List<String>> chatHistory = new HashMap<>();

    @Resource
    private ChatMemory chatMemory;

    @Override
    public void save(String type, String chatId) {
        List<String> strings = chatHistory.getOrDefault(type, new ArrayList<>());
        strings.add(chatId);
        chatHistory.put(type, strings);
    }

    @Override
    public List<String> getChatIds(String type) {
        return chatHistory.getOrDefault(type, new ArrayList<>());
    }

    @Override
    public List<Message> getChatMessage(String type, String chatId) {
        return chatMemory.get(chatId, Integer.MAX_VALUE);
    }


}
