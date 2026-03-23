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


@Slf4j
@RestController
@RequestMapping("/chat/agent")
public class ChatAgentController {

    @Resource
    private ChatClient chatClient;

    @PostMapping("/default")
    public SseEmitter demo(@RequestBody ChatRequest request) {

        if (StringUtils.isBlank(request.getConversationId())){
            request.setConversationId(IdUtil.simpleUUID());
        }

        Flux<String> content = chatClient.prompt()
                .user(request.getText())
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, request.getConversationId())) // 用户会话记忆
                .stream().content();

        SseEmitter emitter = new SseEmitter();

        content.subscribe(
                chunk -> {
                    try {
                        ChatResponse chatResponse = new ChatResponse(request.getConversationId(), chunk);
                        emitter.send(chatResponse.toString());
                    } catch (Exception e) {
                        log.error("Error sending SSE event", e);
                        emitter.completeWithError(e);
                    }
                },
                error -> {
                    log.error("Error in content stream", error);
                    try {
                        emitter.completeWithError(error);
                    } catch (Exception e) {
                        log.error("Error completing SSE emitter", e);
                    }
                },
                () -> {
                    try {
                        emitter.complete();
                    } catch (Exception e) {
                        log.error("Error completing SSE emitter", e);
                    }
                }
        );

        return emitter;
    }
}
