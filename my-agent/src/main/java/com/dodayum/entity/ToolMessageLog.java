package com.dodayum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 工具调用日志
 */
@Data
@Accessors(chain = true)
@TableName(value = "tool_message_log")
public class ToolMessageLog {

    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 方法名
     */
    private String methodName;
    /**
     * 入参
     */
    private String input;
    /**
     * 出参
     */
    private String output;
    /**
     * 是否报错：0-否，1-是
     */
    private Boolean isError;
    /**
     * 报错信息
     */
    private String errorMessage;
    /**
     * 耗时（毫秒）
     */
    private Long useTime;
    /**
     * 创建时间
     */
    private Date createdTime;
}
