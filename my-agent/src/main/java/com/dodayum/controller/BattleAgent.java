package com.dodayum.controller;

import com.dodayum.model.request.ChatRequest;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/agent/battle")
public class BattleAgent {

    @Resource(name = "battlePeople1ChatClient")
    private ChatClient battlePeople1ChatClient;

    @Resource(name = "battlePeople2ChatClient")
    private ChatClient battlePeople2ChatClient;


    private String text = "你先介绍一下自己";

    @PostMapping("/do")
    public void hong(@RequestBody ChatRequest into) {

        this.text = into.getText();

        CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(() -> {
            int a = 0;
            do {
                try {
                    aaa();
                    log.info("完成第" + a + "次对话");
                } catch (Exception e) {
                    log.error("报错了", e);
                    break;
                }
                a += 1;
                log.info("当前循环了{}次", a);
            } while (a < 30);
        });

        try {
//            voidCompletableFuture.get();
        } catch (Exception e) {
            log.error("任务出现异常：",e);
        }

    }


    private void aaa() {
        this.text = battlePeople1ChatClient.prompt()
                .user(this.text)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, "chat-battle-bing")) // 用户会话记忆
                .call()
                .content();
        if (StringUtils.isEmpty(this.text)) {
            System.out.println("this");
            this.text = "你怎么不说话了";
        }
        System.out.println(this.text);

        System.out.println("================================================================================================================================================================================================================================");

        this.text = battlePeople2ChatClient.prompt()
                .user(this.text)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, "chat-battle-liu")) // 用户会话记忆
                .call()
                .content();
        if (StringUtils.isEmpty(this.text)) {
            System.out.println("this");
            this.text = "你怎么不说话了";
        }
        System.out.println(this.text);

    }

}
