package com.dodayum.service.impl;

import com.dodayum.service.AgentMessageService;
import com.dodayum.service.MyChatMemoryService;
import jakarta.annotation.Resource;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class MyChatMemoryServiceImpl implements MyChatMemoryService {

    @Resource
    private AgentMessageService agentMessageService;

    @Override
    public void add(@NonNull String conversationId, @NonNull List<Message> messages) {
        agentMessageService.add(conversationId,messages);
    }

    @Override
    public @NonNull List<Message> get(@NonNull String conversationId) {
        return agentMessageService.getByConversationId(conversationId);
    }

    @Override
    public void clear(@NonNull String conversationId) {
        agentMessageService.clearByConversationId(conversationId);
    }
}
