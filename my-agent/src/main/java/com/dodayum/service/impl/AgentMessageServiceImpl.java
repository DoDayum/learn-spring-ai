package com.dodayum.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dodayum.mapper.AgentMessage;
import com.dodayum.mapper.AgentMessageMapper;
import com.dodayum.service.AgentMessageService;
import jakarta.annotation.Resource;
import lombok.NonNull;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class AgentMessageServiceImpl extends ServiceImpl<AgentMessageMapper, AgentMessage> implements AgentMessageService {

    @Resource
    private AgentMessageMapper agentMessageMapper;

    @Override
    public List<Message> getByConversationId(String conversationId) {
        LambdaQueryWrapper<AgentMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AgentMessage::getConversationId, conversationId);
        queryWrapper.orderByAsc(AgentMessage::getCreatedTime); // 按时间顺序排序
        List<AgentMessage> agentMessages = agentMessageMapper.selectList(queryWrapper);

        List<Message> response = new ArrayList<>();
        for (AgentMessage agentMessage : agentMessages) {
            Message message = JSON.parseObject(agentMessage.getContent(), Message.class);
            response.add(message);
        }

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(String conversationId, List<Message> messages) {
        addWithDetails(conversationId, messages, null, null, null);
    }

    /**
     * 增强版的消息添加方法，支持更多字段
     * @param conversationId 会话ID
     * @param messages 消息列表
     * @param userId 用户ID
     * @param source 消息来源
     * @param status 消息状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void addWithDetails(String conversationId, List<Message> messages, String userId, String source, String status) {
        List<AgentMessage> needInsert = new ArrayList<>();
        Date now = new Date();
        
        messages.forEach(message -> {
            AgentMessage agentMessage = new AgentMessage();
            agentMessage.setConversationId(conversationId);
            agentMessage.setContent(JSON.toJSONString(message));
            agentMessage.setCreatedTime(now);
            agentMessage.setUpdatedTime(now);
            
            // 设置消息类型
            if (message != null) {
                MessageType type = message.getMessageType();
                if (type != null) {
                    agentMessage.setMessageType(type.name());
                }
            }
            
            // 设置可选字段
            if (StringUtils.isNotBlank(userId)) {
                agentMessage.setUserId(userId);
            }
            if (StringUtils.isNotBlank(source)) {
                agentMessage.setSource(source);
            }
            if (StringUtils.isNotBlank(status)) {
                agentMessage.setStatus(status);
            } else {
                agentMessage.setStatus("sent"); // 默认状态
            }
            
            needInsert.add(agentMessage);
        });

        // 使用批量插入提高性能
        if (!needInsert.isEmpty()) {
            this.saveBatch(needInsert);
        }
    }

    @Override
    public void clearByConversationId(@NonNull String conversationId) {
        agentMessageMapper.delete(new LambdaQueryWrapper<AgentMessage>().eq(AgentMessage::getConversationId, conversationId));
    }

    /**
     * 获取用户的所有对话列表
     * @param userId 用户ID
     * @return 会话ID列表
     */
    public List<String> getUserConversations(String userId) {
        LambdaQueryWrapper<AgentMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AgentMessage::getUserId, userId);
        queryWrapper.select(AgentMessage::getConversationId);
        queryWrapper.groupBy(AgentMessage::getConversationId);
        queryWrapper.orderByDesc(AgentMessage::getCreatedTime);
        
        List<AgentMessage> messages = agentMessageMapper.selectList(queryWrapper);
        List<String> conversationIds = new ArrayList<>();
        messages.forEach(msg -> conversationIds.add(msg.getConversationId()));
        
        return conversationIds;
    }

    /**
     * 获取会话的基本信息（用于对话回顾列表显示）
     * @param conversationId 会话ID
     * @return 会话的最新消息和时间
     */
    public AgentMessage getConversationInfo(String conversationId) {
        LambdaQueryWrapper<AgentMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AgentMessage::getConversationId, conversationId);
        queryWrapper.orderByDesc(AgentMessage::getCreatedTime);
        queryWrapper.last("LIMIT 1");
        
        return agentMessageMapper.selectOne(queryWrapper);
    }

}
