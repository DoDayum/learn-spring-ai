import com.alibaba.fastjson2.JSON;
import com.dodayum.MyAgentApplication;
import com.dodayum.tools.DemoTools;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

@SpringBootTest(classes = MyAgentApplication.class)
@Slf4j
public class ToolDemoTest {

    @Resource
    private DemoTools demoTools;


    @Test
    public void test() {

        Map<String, String> systemInfo = demoTools.getSystemInfo();
        System.out.println(JSON.toJSONString(systemInfo));
        String s = demoTools.doShellJob(null);
        System.out.println(s);

    }

}
