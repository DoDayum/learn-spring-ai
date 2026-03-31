package com.dodayum.service;

import com.dodayum.entity.ToolMessageLog;

/**
 * 工具消息日志服务
 */
public interface ToolMessageLogService {
    /**
     * 添加日志
     *
     * @param toolMessageLog {@link ToolMessageLog} 工具消息日志
     */
    void add(ToolMessageLog toolMessageLog);
}
