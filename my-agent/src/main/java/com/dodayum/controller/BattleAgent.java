package com.dodayum.controller;

import com.dodayum.model.request.ChatRequest;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Slf4j
@RestController
@RequestMapping("/agent/battle")
public class BattleAgent {

    @Resource(name = "honghongChatClient")
    private ChatClient honghongChatClient;

    @Resource(name = "liuJieChatClient")
    private ChatClient liuJieChatClient;


    private String text = "你先介绍一下自己";

    @PostMapping("/hong")
    public void hong(@RequestBody ChatRequest into) throws ExecutionException, InterruptedException {

        text = into.getText();

        CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(() -> {
            int a = 0;
            do {
                try {
                    aaa();
                } catch (Exception e) {
                    log.error("报错了",e);
                    break;
                }
                a += 1;
                log.info("当前循环了{}次", a);
            } while (a < 30);
        });

        voidCompletableFuture.get();

    }


    private void aaa(){
        text = honghongChatClient.prompt()
                .user(text)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, "chat-battle-hong")) // 用户会话记忆
                .call()
                .content();

        text = liuJieChatClient.prompt()
                .user(text)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, "chat-battle-liu")) // 用户会话记忆
                .call()
                .content();

    }

}
