package com.dodayum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 会话记录
 */
@Data
@TableName(value = "agent_message")
@Accessors(chain = true)
public class AgentMessage {

    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 会话id
     */
    private String conversationId;
    /**
     * 会话类型
     */
    private String messageType;
    /**
     * 会话内容
     */
    private String content;
    /**
     * 创建时间
     */
    private Date createdTime;
}
