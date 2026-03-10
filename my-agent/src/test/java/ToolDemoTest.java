import cn.hutool.core.util.IdUtil;
import com.dodayum.MyAgentApplication;
import com.dodayum.service.MyChatMemoryService;
import com.dodayum.tools.DemoTools;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = MyAgentApplication.class)
@Slf4j
public class ToolDemoTest {

    @Resource
    private OllamaChatModel ollamaChatModel;
    @Resource
    private MyChatMemoryService myChatMemoryService;
    @Resource
    private DemoTools demoTools;


    @Test
    public void test() {

        ChatClient chatClient = ChatClient
                .builder(ollamaChatModel)
                .defaultSystem("你叫小明")
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        MessageChatMemoryAdvisor.builder(myChatMemoryService).build() // 会话记忆
                )
                .defaultTools(demoTools)
                .build();

        String demoChatId = "tool-demo-" + IdUtil.fastUUID();
        log.info("==========demoChatId={}", demoChatId);
        String response = chatClient.prompt()
//                .user("介绍一下你自己")
                .user("我的系统信息是啥样的，告诉我，查询id是abc123")
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, demoChatId)) // 用户会话记忆
                .call()
                .content();
        System.out.println(response);


    }

}
