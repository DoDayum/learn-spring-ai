package com.dodayum.service.impl;

import com.dodayum.entity.ToolMessageLog;
import com.dodayum.mapper.ToolMessageLogMapper;
import com.dodayum.service.ToolMessageLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class ToolMessageLogServiceImpl implements ToolMessageLogService {

    @Resource
    private ToolMessageLogMapper toolMessageLogMapper;

    @Override
    public void add(ToolMessageLog toolMessageLog) {
        toolMessageLogMapper.insert(toolMessageLog);
    }
}
