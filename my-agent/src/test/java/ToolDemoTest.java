import com.dodayum.MyAgentApplication;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = MyAgentApplication.class)
@Slf4j
public class ToolDemoTest {

    @Resource
    private ChatClient toolChatClient;


    @Test
    public void test() {
        String demoChatId = "tool-demo-chat-id";
        String response =
                toolChatClient.prompt()
                        .user("我的系统信息是啥样的，告诉我")
                        .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, demoChatId)) // 用户会话记忆
                        .call()
                        .content();
        log.info(response);
    }

}
