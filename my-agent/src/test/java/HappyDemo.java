import cn.hutool.core.util.IdUtil;
import com.dodayum.MyAgentApplication;
import com.dodayum.service.MyChatMemoryService;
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
public class HappyDemo {

    @Resource
    private OllamaChatModel ollamaChatModel;
    @Resource
    private MyChatMemoryService  myChatMemoryService;


    @Test
    public void aaa() {

        String conversationId = IdUtil.simpleUUID();

        System.out.println(conversationId);

        ChatClient chatClient = ChatClient
                .builder(ollamaChatModel)
                .defaultSystem("你是一名程序员，每次回复不超过20个字")
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),// 配置日志advisor
                        MessageChatMemoryAdvisor.builder(myChatMemoryService).build() // 会话记忆
                )
                .build();



        String content = chatClient
                .prompt()
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId)) // 用户会话记忆
                .user("你是谁")
                .call()
                .content();

        System.out.println(content);

    }
}
