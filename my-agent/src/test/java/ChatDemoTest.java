import com.dodayum.MyAgentApplication;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = MyAgentApplication.class)
@Slf4j
public class ChatDemoTest {

    @Resource
    private ChatClient chatClient;

    @Test
    public void test() {
        String demoChatId = "default";
        String response;

        response =
                chatClient.prompt().user("我给你起个名字，你叫DoDayumqweqweqweqwe")
                        .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, demoChatId)) // 用户会话记忆
                        .call().content();
        log.info(response);

        log.info("==========================================================================");

        response =
                chatClient.prompt().user("我之前给你起了名字，你叫什么名字")
                        .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, demoChatId)) // 用户会话记忆
                        .call().content();
        log.info(response);
    }

}
