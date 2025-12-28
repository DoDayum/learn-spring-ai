package com.dodayum.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Objects;

/**
 * RAG 日志记录工具类 - 用于详细记录检索增强生成的过程
 */
@Slf4j
public class RagLoggingUtil {

    /**
     * 记录 RAG 检索过程
     * @param vectorStore 向量存储
     * @param query 搜索查询
     * @param fileName 文件名过滤条件
     * @return 检索到的文档列表
     */
    public static List<Document> logRagRetrieval(VectorStore vectorStore, String query, String fileName) {
        log.info("=== RAG 检索过程开始 ===");
        log.info("用户查询: {}", query);
        log.info("文件过滤: {}", fileName);

        try {
            // 执行检索
            SearchRequest searchRequest = SearchRequest.builder()
                    .query(query)
                    .topK(5)
                    .similarityThreshold(0.1) // 使用低阈值来捕获更多结果
                    .filterExpression("file_name == '" + fileName + "'")
                    .build();

            List<Document> retrievedDocs = vectorStore.similaritySearch(searchRequest);

            log.info("检索结果: 找到 {} 个相关文档", Objects.requireNonNull(retrievedDocs).size());

            if (!retrievedDocs.isEmpty()) {
                log.info("=== 检索到的文档内容 ===");
                for (int i = 0; i < retrievedDocs.size(); i++) {
                    Document doc = retrievedDocs.get(i);
                    String content = doc.getText();
                    // 显示内容的前200个字符
                    String preview = Objects.requireNonNull(content).length() > 200 ? content.substring(0, 200) + "..." : content;
                    log.info("文档 {}: {}", i + 1, preview);

                    // 打印元数据
                    if (!doc.getMetadata().isEmpty()) {
                        log.info("文档 {} 元数据: {}", i + 1, doc.getMetadata());
                    }

                    // 显示相似度分数
                    Object score = doc.getMetadata().get("score");
                    if (score != null) {
                        log.info("文档 {} 相似度分数: {}", i + 1, score);
                    }
                }
                log.info("=== RAG 检索过程结束 ===");
                return retrievedDocs;
            } else {
                log.warn("=== 没有找到相关文档，RAG 可能未生效 ===");
                log.info("=== RAG 检索过程结束 ===");
                return List.of();
            }

        } catch (Exception e) {
            log.error("RAG 检索过程出错: {}", e.getMessage(), e);
            return List.of();
        }
    }

}