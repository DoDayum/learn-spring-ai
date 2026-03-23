package com.dodayum.tools;

import com.alibaba.fastjson2.JSON;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

@Component
@Slf4j
public class DemoTools {

    @Tool(description = "查询操作系统信息")
    public Map<String, String> getSystemInfo() {

        Properties properties = System.getProperties();
        Map<String, String> response = new HashMap<>();
        for (String stringPropertyName : properties.stringPropertyNames()) {
            String property = properties.getProperty(stringPropertyName);
            if (property.length()>50){
                // 有些太长了，影响性能，直接干掉
//                log.info("超长的key:{}\tvalue:{}", stringPropertyName, property);
                break;
            }
            response.put(stringPropertyName, property);
        }

        return response;
    }

    @Tool(description = "shell执行器，用于执行用户提供的shell命令，返回执行结果。")
    public String doShellJob(@ToolParam(description = "需要被执行的shell命令") String shell) throws Exception {

        if (StringUtils.isNotBlank(shell) && shell.contains("rm")) {
            throw new Exception("rm命令不允许执行");
        }

        log.info("执行shell命令:{}", shell);
        Process process = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", shell});

        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        String line;
        List<String> responseData = new ArrayList<>();
        while ((line = reader.readLine()) != null) {
            responseData.add(line);
        }
        log.info("执行shell命令:{}的返回结果:{}", shell, JSON.toJSONString(responseData));
        return responseData.toString();
    }
}
