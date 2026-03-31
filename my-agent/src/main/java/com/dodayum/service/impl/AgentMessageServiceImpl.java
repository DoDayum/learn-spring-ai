package com.dodayum.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dodayum.entity.AgentMessage;
import com.dodayum.mapper.AgentMessageMapper;
import com.dodayum.service.AgentMessageService;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.*;


@Service
@Slf4j
public class AgentMessageServiceImpl extends ServiceImpl<AgentMessageMapper, AgentMessage> implements AgentMessageService {

    @Resource
    private AgentMessageMapper agentMessageMapper;

    @Override
    public List<Message> getByConversationId(String conversationId) {
        LambdaQueryWrapper<AgentMessage> queryWrapper = new LambdaQueryWrapper<AgentMessage>()
                .eq(AgentMessage::getConversationId, conversationId)
                .orderByAsc(AgentMessage::getCreatedTime);
        Long l = agentMessageMapper.selectCount(queryWrapper);
        List<AgentMessage> agentMessages;
        if (l > 20) {
            // TODO 上下文用agent进行压缩，或者直接怼进去向量
            AgentMessage agentMessage = this.compressChatRecords(conversationId);
            agentMessages = Collections.singletonList(agentMessage);
        } else {
            agentMessages = agentMessageMapper.selectList(queryWrapper);
        }

        List<Message> response = new ArrayList<>();
        for (AgentMessage agentMessage : agentMessages) {
            Message responseData = null;
            if (agentMessage.getMessageType().equals(MessageType.USER.getValue())) {
                responseData = new UserMessage(agentMessage.getContent());
            }
            if (agentMessage.getMessageType().equals(MessageType.ASSISTANT.getValue())) {
                responseData = new AssistantMessage(agentMessage.getContent());
            }
            if (agentMessage.getMessageType().equals(MessageType.SYSTEM.getValue())) {
                responseData = new SystemMessage(agentMessage.getContent());
            }
            // TODO 还有一个tool
            if (!ObjectUtils.isEmpty(responseData)) {
                response.add(responseData);
            }
        }

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(String conversationId, List<Message> messages) {
        List<AgentMessage> needInsert = new ArrayList<>();
        for (Message message : messages) {
            AgentMessage agentMessage = new AgentMessage();
            agentMessage.setConversationId(conversationId);
            agentMessage.setMessageType(message.getMessageType().getValue());
            agentMessage.setContent(message.getText());
            agentMessage.setCreatedTime(new Date());
            needInsert.add(agentMessage);
        }
        this.saveBatch(needInsert);
    }


    @Override
    public void clearByConversationId(@NonNull String conversationId) {
        agentMessageMapper.delete(new LambdaQueryWrapper<AgentMessage>().eq(AgentMessage::getConversationId, conversationId));
    }

    @Resource
    private ChatClient informationCompression;

    /**
     * 根据聊天记录进行压缩
     *
     * @param conversationId 对话id
     * @return 总结后的对象
     */
    public AgentMessage compressChatRecords(String conversationId) {
        if (StringUtils.isBlank(conversationId)) {
            return new AgentMessage();
        }
        List<AgentMessage> agentMessages = agentMessageMapper.selectList(new LambdaQueryWrapper<AgentMessage>().eq(AgentMessage::getConversationId, conversationId));
        int messageCount = 0;
        for (AgentMessage agentMessage : agentMessages) {
            String content = agentMessage.getContent();
            if (StringUtils.isNotEmpty(content)) {
                int contextLength = content.length();
                messageCount += contextLength;
            }
        }
        log.info("上下文开始压缩conversationId:{}，需要被压缩的大小：{}", conversationId, messageCount);
        String content = informationCompression.prompt()
                .user(JSON.toJSONString(agentMessages))
                .call().content();
        log.info("conversationId:{}压缩完成，压缩后的大小：{}", conversationId, Objects.requireNonNull(content).length());
        // 删除旧的聊天记录，将压缩后的直接设置为system级别
        this.clearByConversationId(conversationId);
        AgentMessage agentMessage = new AgentMessage();
        agentMessage.setConversationId(conversationId);
        agentMessage.setMessageType(MessageType.SYSTEM.getValue());
        agentMessage.setContent(content);
        agentMessage.setCreatedTime(new Date());
        agentMessageMapper.insert(agentMessage);
        return agentMessage;
    }

}
