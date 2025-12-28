package com.dodayum.controller;

import com.dodayum.model.request.ChatRequest;
import com.dodayum.service.RagService;
import com.dodayum.service.MyVectorStoreService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/demo/rag")
public class RagDemoController {


    @Resource
    private RagService ragService;

    @Autowired
    private VectorStore vectorStore;

    @Resource
    private MyVectorStoreService myVectorStoreService;

    @PostMapping("/build")
    public void buildVectorStore(@RequestParam("file") MultipartFile file) {
        // 1.创建PDF的读取器
        PagePdfDocumentReader reader = new PagePdfDocumentReader(
                file.getResource(), // 文件源
                PdfDocumentReaderConfig.builder()
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                        .withPagesPerDocument(1) // 每1页PDF作为一个Document
                        .build()
        );
        // 2.读取PDF文档，拆分为Document
        List<Document> documents = reader.read();
        // 3.写入向量库
        vectorStore.add(documents);
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest input) {
        log.info("收到RAG聊天请求: {}", input.getText());
        
        // 使用RAG服务进行基于向量搜索的智能问答
        String response = ragService.ragChat(input);
        
        log.info("RAG回答: {}", response);
        return response;
    }

    /**
     * 获取向量存储状态信息
     */
    @GetMapping("/status")
    public Map<String, Object> getVectorStoreStatus() {
        Map<String, Object> status = new HashMap<>();
        
        if (myVectorStoreService != null) {
            int docCount = myVectorStoreService.getDocumentCount();
            status.put("documentCount", docCount);
            status.put("vectorDimension", 768); // qwen3-embedding:0.6b model
            status.put("status", docCount > 0 ? "ready" : "empty");
        } else {
            status.put("status", "vectorStore not available");
        }
        
        return status;
    }

    /**
     * 清空向量存储
     */
    @PostMapping("/clear")
    public String clearVectorStore() {
        try {
            if (myVectorStoreService != null) {
                int beforeCount = myVectorStoreService.getDocumentCount();
                myVectorStoreService.clearAllDocuments();
                log.info("向量存储已清空，删除了 {} 个文档", beforeCount);
                return String.format("向量存储已清空，删除了 %d 个文档", beforeCount);
            } else {
                return "向量存储服务不可用";
            }
        } catch (Exception e) {
            log.error("清空向量存储失败", e);
            return "清空失败: " + e.getMessage();
        }
    }

    /**
     * 测试向量搜索功能
     */
    @PostMapping("/test-search")
    public Map<String, Object> testVectorSearch(@RequestParam("query") String query) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            if (myVectorStoreService != null) {
                // 使用我们的自定义向量存储进行搜索
                List<Document> results = myVectorStoreService.similaritySearch(
                    org.springframework.ai.vectorstore.SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .build()
                );
                
                result.put("query", query);
                if (CollectionUtils.isEmpty(results)) {
                    result.put("resultsCount", 0);
                }else {
                    result.put("resultsCount", results.size());
                }
                result.put("results", results);
                result.put("status", "success");
            } else {
                result.put("status", "error");
                result.put("message", "向量存储服务不可用");
            }
        } catch (Exception e) {
            log.error("向量搜索测试失败", e);
            result.put("status", "error");
            result.put("message", e.getMessage());
        }
        
        return result;
    }
}
