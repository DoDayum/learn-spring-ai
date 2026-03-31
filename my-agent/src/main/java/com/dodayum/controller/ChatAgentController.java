package com.dodayum.controller;

import cn.hutool.core.util.IdUtil;
import com.dodayum.model.request.ChatRequest;
import com.dodayum.model.response.ChatResponse;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;


@Slf4j
@RestController
@RequestMapping("/chat/agent")
public class ChatAgentController {

    @Resource
    private ChatClient chatClient;

    @PostMapping("/default")
    public SseEmitter defaultChat(@RequestBody ChatRequest request) {
        if (StringUtils.isBlank(request.getConversationId())) {
            request.setConversationId(IdUtil.simpleUUID());
        }

        Flux<String> content = chatClient.prompt()
                .user(request.getText())
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, request.getConversationId()))
                .stream()
                .content();

        SseEmitter emitter = new SseEmitter();
        AtomicBoolean completed = new AtomicBoolean(false);

        content.subscribe(
                data -> sendOrComplete(emitter, completed, request.getConversationId(), data, null),
                error -> sendOrComplete(emitter, completed, request.getConversationId(), null, error),
                () -> completeEmitter(emitter, completed)
        );

        return emitter;
    }

    private void sendOrComplete(SseEmitter emitter, AtomicBoolean completed, String conversationId, String data, Throwable error) {
        if (!completed.compareAndSet(false, true)) {
            return;
        }

        try {
            if (error != null) {
                log.error("流报错了", error);
                emitter.completeWithError(error);
            } else if (data != null) {
                emitter.send(new ChatResponse(conversationId, data).toString());
            }
        } catch (IOException e) {
            log.error("发送数据失败", e);
            emitter.completeWithError(e);
        }
    }

    private void completeEmitter(SseEmitter emitter, AtomicBoolean completed) {
        if (completed.compareAndSet(false, true)) {
            log.info("流已完成");
            emitter.complete();
        }
    }

    @PostMapping("/call")
    public String callChat(@RequestBody ChatRequest request) {
        if (StringUtils.isBlank(request.getConversationId())) {
            request.setConversationId(IdUtil.simpleUUID());
        }

        return chatClient.prompt()
                .user(request.getText())
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, request.getConversationId()))
                .call().content();
    }

}
