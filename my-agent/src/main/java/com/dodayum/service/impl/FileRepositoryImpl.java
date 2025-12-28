package com.dodayum.service.impl;

import com.dodayum.service.FileRepository;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.Properties;

@Service
public class FileRepositoryImpl implements FileRepository {

    @jakarta.annotation.Resource
    private VectorStore vectorStore;

    // 为啥要用这个？？？？
    private final Properties chatFiles = new Properties();

    @Override
    public void save(String chatId, Resource resource) throws Exception {

        if (ObjectUtils.isEmpty(resource)) return;
        if (StringUtils.isBlank(resource.getFilename())) return;

        File target = new File(resource.getFilename());
        if (!target.exists()){
            Files.copy(resource.getInputStream(),target.toPath());
        }
        chatFiles.put(chatId, target.getAbsolutePath());

    }

    @Override
    public Resource getFileByChatId(String chatId) {
        String property = chatFiles.getProperty(chatId);
        return new FileSystemResource(property);
    }

    @PostConstruct
    private void init() {
        FileSystemResource pdfResource = new FileSystemResource("chat-pdf.properties");
        if (pdfResource.exists()) {
            try {
                chatFiles.load(new BufferedReader(new InputStreamReader(pdfResource.getInputStream(), StandardCharsets.UTF_8)));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        FileSystemResource vectorResource = new FileSystemResource("chat-pdf.json");
        if (vectorResource.exists()) {
            SimpleVectorStore simpleVectorStore = (SimpleVectorStore) vectorStore;
            simpleVectorStore.load(vectorResource);
        }
    }

    @PreDestroy
    private void persistent() {
        try {
            chatFiles.store(new FileWriter("chat-pdf.properties"), LocalDateTime.now().toString());
            SimpleVectorStore simpleVectorStore = (SimpleVectorStore) vectorStore;
            simpleVectorStore.save(new File("chat-pdf.json"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
