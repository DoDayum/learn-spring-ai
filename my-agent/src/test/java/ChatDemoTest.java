import cn.hutool.core.util.IdUtil;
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
//        String demoChatId = "e6acf4bee13b4c5a82ae0136a3419560";
        String demoChatId = IdUtil.simpleUUID();
        System.out.println(demoChatId);
        String response;

        response =
                chatClient.prompt()
                        .user("1+1等于多少")
                        .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, demoChatId)) // 用户会话记忆
                        .call()
                        .content();
        log.info(response);

        log.info("==========================================================================");

        response =
                chatClient.prompt()
                        .user("我上一个问的问题是什么")
                        .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, demoChatId)) // 用户会话记忆
                        .call()
                        .content();
        log.info(response);
    }

}
