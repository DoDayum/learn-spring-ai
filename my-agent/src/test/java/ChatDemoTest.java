import com.dodayum.MyAgentApplication;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = MyAgentApplication.class)
public class ChatDemoTest {

    @Resource
    private ChatClient chatClient;

    @Test
    public void test() {
        String response = chatClient.prompt().user("介绍一下你自己").call().content();
        System.out.println(response);
    }

}
