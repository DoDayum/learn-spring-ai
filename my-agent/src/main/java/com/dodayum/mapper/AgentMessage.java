package com.dodayum.mapper;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@TableName(value = "agent_message")
@Accessors(chain = true)
public class AgentMessage {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private String conversationId;
    private String userId; // 用户ID，支持多用户场景
    private String messageType; // 消息类型：user, system, assistant
    private String content; // 消息内容
    private String source; // 消息来源：web, mobile, api等
    private String status; // 消息状态：sent, read, processed
    private Date createdTime; // 创建时间
    private Date updatedTime; // 更新时间

}
