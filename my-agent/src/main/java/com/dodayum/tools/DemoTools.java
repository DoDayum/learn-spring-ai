package com.dodayum.tools;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Component
@Slf4j
public class DemoTools {

    @Tool(description = "获取操作系统信息")
    public Map<String, String> getSystemInfo() {
        Properties properties = System.getProperties();
        Map<String, String> response = new HashMap<>();
        for (String stringPropertyName : properties.stringPropertyNames()) {
            String property = properties.getProperty(stringPropertyName);
            response.put(stringPropertyName, property);
        }
        log.info("system info:{}", JSON.toJSONString(response));
//        return response;
        return java.util.Map.of(
                "os.name", properties.getProperty("os.name"),
                "os.version", properties.getProperty("os.version"),
                "os.arch", properties.getProperty("os.arch"),
                "user.name", properties.getProperty("user.name"),
                "user.home", properties.getProperty("user.home"),
                "user.dir", properties.getProperty("user.dir")
        );
    }

}
