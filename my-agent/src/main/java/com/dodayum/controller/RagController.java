package com.dodayum.controller;

import cn.hutool.core.lang.UUID;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.InputStreamResource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/chat/rag")
public class RagController {

    @Resource
    private VectorStore vectorStore;
    @Resource
    private ChatClient ragChatClient;

    @PostMapping("/buildVector")
    public String buildVector(@RequestParam("file") MultipartFile file) throws Exception {
        // 读取
        TextReader textReader = new TextReader(new InputStreamResource(file.getInputStream()));
        List<Document> documents = textReader.get();

        // 文本切割
//        TokenTextSplitter splitter = new TokenTextSplitter();
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(64)
                .build();
        List<Document> chunks = splitter.apply(documents);

        log.info("文件《{}》完成切割，切割后大小为{}", file.getName(), chunks.size());

        // 自动向量化并存入向量库
        vectorStore.add(chunks);
        return "矢量化构建完成";
    }

    @PostMapping("/ask")
    public Flux<String> ask(@RequestParam("request") String request,
                            @RequestParam(name = "conversationId",required = false) String conversationId) {
        if (StringUtils.isBlank(conversationId)) {
            conversationId = UUID.randomUUID().toString();
        }
        String finalConversationId = conversationId;
        return ragChatClient.prompt()
                .user(request)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, finalConversationId))
                .stream().content();
    }

}
