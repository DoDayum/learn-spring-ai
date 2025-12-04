package com.dodayum.controller;

import cn.hutool.core.util.IdUtil;
import com.dodayum.model.request.ChatRequest;
import com.dodayum.model.response.ChatResponse;
import com.dodayum.model.response.ChatVO;
import com.dodayum.service.AgentMessageService;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


@Slf4j
@RestController
@RequestMapping("/chat/agent")
public class ChatAgentController {

    @Resource
    private ChatClient chatClient;

    @Resource
    private AgentMessageService  agentMessageService;

    @PostMapping("/default")
    public ChatVO demo(@RequestBody ChatRequest request) {

        if (StringUtils.isBlank(request.getConversationId())){
            request.setConversationId(IdUtil.simpleUUID());
        }


        String content = chatClient.prompt()
                .user(request.getText())
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, request.getConversationId())) // 用户会话记忆
                .call()
                .content();
        log.info("========================================================================================================================================");
        log.info(content);
        log.info("========================================================================================================================================");

        List<Message> byConversationId = agentMessageService.getByConversationId(request.getConversationId());

        List<ChatResponse> responsesData = new ArrayList<>();
        for (Message message : byConversationId) {
            String role = message.getMessageType().getValue();
            String text = message.getText();
            ChatResponse chatResponse = new ChatResponse();
            chatResponse.setRole(role);
            chatResponse.setText(text);
            responsesData.add(chatResponse);
        }

        ChatVO response = new ChatVO();
        response.setConversationId(request.getConversationId());
        response.setMessages(responsesData);

        return response;



    }
}
