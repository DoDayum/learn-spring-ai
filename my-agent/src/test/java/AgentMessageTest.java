import com.alibaba.fastjson2.JSON;
import com.dodayum.MyAgentApplication;
import com.dodayum.service.AgentMessageService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.Message;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest(classes = MyAgentApplication.class)
public class AgentMessageTest {

    @Resource
    private AgentMessageService agentMessageService;


    @Test
    public void getTest() {
        List<Message> demo = agentMessageService.getByConversationId("default");
        System.out.println(JSON.toJSONString(demo));
    }

}
