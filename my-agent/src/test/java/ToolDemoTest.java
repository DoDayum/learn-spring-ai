import com.alibaba.fastjson2.JSON;
import com.dodayum.MyAgentApplication;
import com.dodayum.model.dto.SerpapiResponseDTO;
import com.dodayum.tools.SystemTools;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

@SpringBootTest(classes = MyAgentApplication.class)
@Slf4j
public class ToolDemoTest {

    @Resource
    private SystemTools systemTools;


    @Test
    public void test() {

        Map<String, String> systemInfo = systemTools.getSystemInfo();
        System.out.println(JSON.toJSONString(systemInfo));
        String s = systemTools.doShellJob(null);
        System.out.println(s);
        List<SerpapiResponseDTO> aaa = systemTools.getInfoByNetwork("你好啊");
        System.out.println(aaa);

    }

    @Test
    public void networkTest(){
        String serpApiKey = systemTools.serpApiKey;
        System.out.println(serpApiKey);
    }

}
