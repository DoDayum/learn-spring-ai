package com.dodayum.tools;

import com.alibaba.fastjson2.JSON;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

@Component
@Slf4j
public class DemoTools {

    @Tool(description = "查询操作系统信息")
    public Map<String, String> getSystemInfo() {
        log.info("开始调用*查询操作系统信息*");
        // 白名单：只返回对Agent有用的关键系统信息
        List<String> importantKeys = Arrays.asList(
                // 核心版本
                "java.version", "java.vendor", "java.home", "java.vm.name", "java.vm.version", "java.specification.version", "java.runtime.name",
                // 编码与区域
                "file.encoding", "sun.jnu.encoding", "native.encoding", "user.language", "user.country", "user.timezone",
                // 系统与路径
                "os.name", "os.version", "os.arch", "user.dir", "java.io.tmpdir", "user.home",
                // 路径与命令
                "sun.java.command",
                // 其他常见配置
                "line.separator", "path.separator", "file.separator"
        );

        Properties properties = System.getProperties();
        Map<String, String> response = new HashMap<>();
        // 有些文字太长了，不如压缩一下文字
        if (properties.stringPropertyNames().size() > 40) {
            for (String importantKey : importantKeys) {
                response.put(importantKey, properties.getProperty(importantKey));
            }
        } else {
            for (String stringPropertyName : properties.stringPropertyNames()) {
                String property = properties.getProperty(stringPropertyName);
                response.put(stringPropertyName, property);
            }
        }
        return response;
    }


    @Tool(description = "shell执行器")
    public String doShellJob(@ToolParam(description = "需要被执行的shell命令") String shell) {
        log.info("开始调用*shell执行器*");
        String osName = System.getProperty("os.name");
        if (osName.contains("Windows")) {
            return "对不起，当前agent系统不支持执行windows命令，您想要执行的命令：" + shell;
        } else {
            if (StringUtils.isNotBlank(shell) && shell.contains("rm")) {
                return "rm命令不允许执行，您想要执行的命令：" + shell;
            }
            log.info("执行shell命令:{}", shell);
            Process process;
            try {
                process = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", shell});
            } catch (IOException e) {
                log.error("shell执行器执行报错", e);
                return "shell执行器执行报错，报错内容：" + e.getMessage();
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            List<String> responseData = new ArrayList<>();
            while (true) {
                try {
                    if ((line = reader.readLine()) == null) break;
                } catch (IOException e) {
                    log.error("获取shell执行器返回结果报错", e);
                    return "获取shell执行器返回结果报错，报错内容" + e.getMessage();
                }
                responseData.add(line);
            }
            log.info("执行shell命令:{}的返回结果:{}", shell, JSON.toJSONString(responseData));
            return responseData.toString();
        }
    }
}
