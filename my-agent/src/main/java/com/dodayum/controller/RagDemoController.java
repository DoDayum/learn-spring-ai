package com.dodayum.controller;

import com.dodayum.advisor.RagLoggingUtil;
import com.dodayum.service.FileRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@RestController
@RequestMapping("/demo/rag")
public class RagDemoController {

    @Resource
    private FileRepository fileRepository;
    @Resource
    private VectorStore vectorStore;
    @Resource
    private ChatClient pdfChatClient;

    @PostMapping("/upload")
    public void upload(@RequestParam("chatId") String chatId, @RequestParam("file") MultipartFile file) throws Exception {
        log.info("开始上传文件: {}, chatId: {}", file.getOriginalFilename(), chatId);

        // 1、保存文件
        fileRepository.save(chatId, file.getResource());

        // 2、写入向量库
        PagePdfDocumentReader reader = new PagePdfDocumentReader(
                file.getResource(),
                PdfDocumentReaderConfig.builder()
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                        .withPagesPerDocument(1)
                        .build()
        );
        List<Document> documents = reader.read();

        // 3、为每个文档添加元数据，标记文件来源
        String fileName = file.getOriginalFilename();
        for (Document doc : documents) {
            doc.getMetadata().put("file_name", fileName);
            doc.getMetadata().put("chat_id", chatId);
            doc.getMetadata().put("upload_time", System.currentTimeMillis());
        }

        vectorStore.add(documents);
        log.info("文件上传完成: {}, 共处理 {} 页文档", fileName, documents.size());
    }

    @PostMapping("/chat")
    public String chat(@RequestParam("chatId") String chatId, @RequestParam("text") String text) {
        org.springframework.core.io.Resource file = fileRepository.getFileByChatId(chatId);

        if (file == null || !file.exists()) {
            log.warn("文件不存在，chatId: {}", chatId);
            return "抱歉，没有找到对应的文件，请先上传PDF文件。";
        }

        String fileName = file.getFilename();
        log.info("开始RAG对话: chatId={}, fileName={}, question={}", chatId, fileName, text);

        // === RAG 验证：先执行检索来验证是否有相关文档 ===
        List<Document> retrievedDocs = RagLoggingUtil.logRagRetrieval(vectorStore, text, fileName);

        if (retrievedDocs.isEmpty()) {
            log.warn("⚠️  警告：没有检索到任何相关文档，RAG 可能无法正常工作！");
            return "⚠️  没有找到与问题相关的文档内容，RAG无法工作。请检查：1) 文件是否正确上传 2) 文档内容是否包含相关信息";
        }

        log.info("✅ RAG验证通过：成功检索到 {} 个相关文档，将用于回答生成", retrievedDocs.size());

        // 调用RAG回答
        String response = pdfChatClient.prompt()
                .user(text)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(advisorSpec -> advisorSpec.param(
                        QuestionAnswerAdvisor.FILTER_EXPRESSION, "file_name == '" + fileName + "'"))
                .call()
                .content();

        log.info("RAG对话完成: response={}", response);
        return response;
    }

    @PostMapping("/debug/search")
    public List<Document> debugSearch(@RequestParam("chatId") String chatId, @RequestParam("query") String query) {
        org.springframework.core.io.Resource file = fileRepository.getFileByChatId(chatId);

        if (file == null || !file.exists()) {
            log.warn("文件不存在，chatId: {}", chatId);
            return List.of();
        }

        String fileName = file.getFilename();
        log.info("调试搜索: chatId={}, fileName={}, query={}", chatId, fileName, query);

        // 执行向量搜索来验证RAG检索是否正常
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(5)
                .similarityThreshold(0.1)
                .filterExpression("file_name == '" + fileName + "'")
                .build();

        List<Document> results = vectorStore.similaritySearch(searchRequest);
        log.info("调试搜索完成，找到 {} 个相关文档", Objects.requireNonNull(results).size());

        return results;
    }

    /**
     * RAG 验证测试：对比有/无 RAG 的回答
     */
    @PostMapping("/test/rag-comparison")
    public Map<String, Object> testRagComparison(@RequestParam("chatId") String chatId, @RequestParam("text") String text) {
        org.springframework.core.io.Resource file = fileRepository.getFileByChatId(chatId);

        if (file == null || !file.exists()) {
            log.warn("文件不存在，chatId: {}", chatId);
            return Map.of("error", "文件不存在，请先上传PDF文件");
        }

        String fileName = file.getFilename();
        log.info("开始RAG对比测试: chatId={}, fileName={}, question={}", chatId, fileName, text);

        // 先检查是否有相关文档
        List<Document> retrievedDocs = RagLoggingUtil.logRagRetrieval(vectorStore, text, fileName);

        Map<String, Object> result = new HashMap<>();
        result.put("chatId", chatId);
        result.put("question", text);
        result.put("fileName", fileName);
        result.put("retrievedDocsCount", retrievedDocs.size());

        if (retrievedDocs.isEmpty()) {
            result.put("ragStatus", "❌ RAG未生效 - 没有找到相关文档");
            result.put("noRagResponse", "无法回答，因为没有找到相关文档内容");
            result.put("ragResponse", "无法回答，因为没有找到相关文档内容");
            return result;
        }

        // 1. 无RAG的回答（直接调用模型，不使用向量存储）
        log.info("=== 测试无RAG回答 ===");
        String noRagResponse = pdfChatClient.prompt()
                .user("请基于你的知识回答以下问题，不要使用任何外部文档：" + text)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, chatId + "-no-rag"))
                .call()
                .content();

        // 2. 有RAG的回答
        log.info("=== 测试有RAG回答 ===");
        String ragResponse = pdfChatClient.prompt()
                .user(text)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(advisorSpec -> advisorSpec.param(
                        QuestionAnswerAdvisor.FILTER_EXPRESSION, "file_name == '" + fileName + "'"))
                .call()
                .content();

        result.put("ragStatus", "✅ RAG生效 - 找到 " + retrievedDocs.size() + " 个相关文档");
        result.put("noRagResponse", noRagResponse);
        result.put("ragResponse", ragResponse);

        // 添加检索到的文档预览
        List<String> docPreviews = retrievedDocs.stream()
                .limit(3)
                .map(doc -> {
                    String content = doc.getText();
                    return Objects.requireNonNull(content).length() > 150 ? content.substring(0, 150) + "..." : content;
                })
                .toList();
        result.put("retrievedDocsPreview", docPreviews);

        log.info("=== RAG对比测试完成 ===");
        return result;
    }

    /**
     * 获取RAG系统的完整状态信息
     */
    @GetMapping("/status")
    public Map<String, Object> getRagStatus(@RequestParam("chatId") String chatId) {
        Map<String, Object> status = new HashMap<>();
        status.put("timestamp", System.currentTimeMillis());
        status.put("chatId", chatId);

        // 检查文件状态
        org.springframework.core.io.Resource file = fileRepository.getFileByChatId(chatId);
        if (file == null || !file.exists()) {
            status.put("fileStatus", "❌ 文件不存在");
            status.put("ragStatus", "❌ RAG无法工作");
            return status;
        }

        String fileName = file.getFilename();
        status.put("fileStatus", "✅ 文件存在: " + fileName);
        status.put("fileName", fileName);

        // 测试向量存储
        try {
            // 使用一个通用查询来测试向量存储
            List<Document> testDocs = vectorStore.similaritySearch(
                SearchRequest.builder()
                    .query("测试查询")
                    .topK(1)
                    .similarityThreshold(0.0)
                    .filterExpression("file_name == '" + fileName + "'")
                    .build()
            );

            if (CollectionUtils.isEmpty(testDocs)) {
                status.put("vectorStoreStatus", "⚠️  向量库中没有此文件的文档");
                status.put("ragStatus", "⚠️  RAG可能无法正常工作");
            } else {
                status.put("vectorStoreStatus", "✅ 向量库正常，包含 " + testDocs.size() + " 个相关文档");
                status.put("ragStatus", "✅ RAG应该可以正常工作");
            }

        } catch (Exception e) {
            status.put("vectorStoreStatus", "❌ 向量库查询出错: " + e.getMessage());
            status.put("ragStatus", "❌ RAG无法工作");
        }

        return status;
    }

}
