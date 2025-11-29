package com.dodayum.service.impl;

import com.dodayum.service.MyChatMemoryService;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class MyChatMemoryServiceImpl implements MyChatMemoryService {
    @Override
    public void add(@NonNull String conversationId, @NonNull List<Message> messages) {
        log.info("add function:\nconversationId:{}, messages:{}", conversationId, messages);
    }

    @Override
    public @NonNull List<Message> get(@NonNull String conversationId) {
        log.info("get function:\nconversationId:{}", conversationId);
        return new ArrayList<>();
    }

    @Override
    public void clear(@NonNull String conversationId) {
        log.info("clear function:\nconversationId:{}", conversationId);
    }
}
