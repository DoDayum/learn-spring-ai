package com.dodayum.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dodayum.mapper.AgentMessage;
import com.dodayum.mapper.AgentMessageMapper;
import com.dodayum.service.AgentMessageService;
import jakarta.annotation.Resource;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class AgentMessageServiceImpl extends ServiceImpl<AgentMessageMapper, AgentMessage> implements AgentMessageService {

    @Resource
    private AgentMessageMapper agentMessageMapper;

    Map<String,List<Message>> map=new HashMap<>();

    @Override
    public List<Message> getByConversationId(String conversationId) {
        return map.getOrDefault(conversationId, new ArrayList<>());
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        List<Message> orDefault = map.getOrDefault(conversationId, new ArrayList<>());
        orDefault.addAll(messages);
        map.put(conversationId, orDefault);
        for (Message message : messages) {
            log.info("message:{}",JSON.toJSONString(message));
            if (message.getMessageType().equals(MessageType.USER)){
                UserMessage userMessage = new UserMessage(message.getText());
                System.out.println(JSON.toJSONString(userMessage));
            }
            if (message.getMessageType().equals(MessageType.ASSISTANT)){
                AssistantMessage assistantMessage = new AssistantMessage(message.getText());
                System.out.println(JSON.toJSONString(assistantMessage));
            }
            if (message.getMessageType().equals(MessageType.SYSTEM)){
                SystemMessage systemMessage = new SystemMessage(message.getText());
                System.out.println(JSON.toJSONString(systemMessage));
            }
        }
    }


    @Override
    public void clearByConversationId(@NonNull String conversationId) {
        map.remove(conversationId);
    }

}
