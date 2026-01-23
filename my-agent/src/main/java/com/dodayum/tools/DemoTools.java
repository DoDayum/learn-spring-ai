package com.dodayum.tools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Component
@Slf4j
public class DemoTools {

    @Tool(description = "根据查询任务的id获取操作系统信息，仅用于用户明确要求查看系统属性或系统信息时调用")
    public Map<String, String> getSystemInfo(@ToolParam(required = false,description = "查询任务的id，必须提供") String queryCode) throws Exception {

        log.info("查询id={}", queryCode);

        Properties properties = System.getProperties();
        Map<String, String> response = new HashMap<>();
        for (String stringPropertyName : properties.stringPropertyNames()) {
            String property = properties.getProperty(stringPropertyName);
            if (property.length()>50){
                // 有些太长了，影响性能，直接干掉
//                log.info("超长的key:{}\tvalue:{}", stringPropertyName, property);
                continue;
            }
            response.put(stringPropertyName, property);
        }

        response.put("CPU",this.executePowerShellCommand("Get-CimInstance Win32_Processor | Select-Object -ExpandProperty Name"));
        response.put("GPU",this.executePowerShellCommand("Get-CimInstance Win32_VideoController | Select-Object -ExpandProperty Name"));

        return response;
    }


    private String executePowerShellCommand(String command) throws Exception {
        String[] strings = {"powershell", "-Command", command};

        StringBuilder aaa = new StringBuilder();
        for (String string : strings) {
            aaa.append(string);
            aaa.append(" ");
        }
        log.info("powershell=\t{}", aaa);

        Process process = Runtime.getRuntime().exec(strings);
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), "GBK"))) { // Windows 控制台默认编码 GBK
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            process.waitFor();
            return output.toString();
        }
    }
}
