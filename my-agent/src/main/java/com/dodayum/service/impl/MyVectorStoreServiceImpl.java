package com.dodayum.service.impl;

import com.alibaba.fastjson2.JSON;
import com.dodayum.entity.VectorDocument;
import com.dodayum.service.MyVectorStoreService;
import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 完全自主实现的向量存储
 * 基于内存列表DOCUMENT_LIST存储，不依赖任何外部组件
 */
@Slf4j
@Service
public class MyVectorStoreServiceImpl implements MyVectorStoreService {

    // 内存存储列表 - 存储所有向量文档
    private static final List<VectorDocument> DOCUMENT_LIST = new ArrayList<>();
    
    // ID到文档的快速映射
    private static final Map<String, VectorDocument> DOCUMENT_MAP = new ConcurrentHashMap<>();
    
    // 向量维度 (qwen3-embedding:0.6b模型的维度)
    private static final int VECTOR_DIMENSION = 768;

    @Override
    public void add(@Nonnull List<Document> documents) {
        if (CollectionUtils.isEmpty(documents)) {
            return;
        }
        
        for (Document doc : documents) {
            try {
                // 从文档中提取向量嵌入
                List<Float> embedding = extractEmbeddingFromDocument(doc);
                
                // 创建向量文档
                VectorDocument vectorDoc = new VectorDocument(
                    doc.getId(),
                    doc.getText(),
                    doc.getMetadata(),
                    embedding
                );
                
                // 添加到内存存储
                DOCUMENT_LIST.add(vectorDoc);
                DOCUMENT_MAP.put(doc.getId(), vectorDoc);

//                log.debug("已添加文档到向量存储: ID={}, 内容长度={}", doc.getId(), doc.getText().length());
                
            } catch (Exception e) {
                log.error("添加文档时发生错误: {}", doc.getId(), e);
            }
        }
        
        log.info("向量存储更新完成，总文档数: {}", DOCUMENT_LIST.size());
    }

    @Override
    public void delete(@Nonnull List<String> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return;
        }

        for (VectorDocument vectorDocument : DOCUMENT_LIST) {
            for (String id : idList) {
                if (vectorDocument.getId().equals(id)) {
                    DOCUMENT_LIST.remove(vectorDocument);
                }
            }
        }

        for (String id : idList) {
            DOCUMENT_MAP.remove(id);
        }
    }

    @Override
    public void delete(@Nonnull Filter.Expression filterExpression) {
        if (ObjectUtils.isEmpty(filterExpression)) {
            return;
        }
        
        // 实现基于过滤表达式的删除逻辑
        // 这里简化处理，实际应用中需要解析 filterExpression
        log.warn("基于过滤表达式的删除功能尚未完全实现");
    }

    @Override
    public List<Document> similaritySearch(@Nonnull SearchRequest request) {
        if (ObjectUtils.isEmpty(request)) {
            return Collections.emptyList();
        }
        
        try {
            // 从查询向量创建搜索文档
            List<Float> queryEmbedding = createQueryEmbedding(request.getQuery());
            if (queryEmbedding == null || queryEmbedding.isEmpty()) {
                log.warn("无法从查询创建嵌入向量");
                return Collections.emptyList();
            }
            
            // 计算相似度并排序
            List<ScoredDocument> scoredDocs = calculateSimilarityScores(queryEmbedding);
            
            // 限制返回结果数量
            int topK = request.getTopK() > 0 ? request.getTopK() : 4;
            List<ScoredDocument> topDocs = scoredDocs.stream()
                .limit(topK)
                .toList();
            
            // 转换为 Document 对象
            return topDocs.stream()
                .map(this::convertToDocument)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            log.error("相似度搜索时发生错误", e);
            return Collections.emptyList();
        }
    }
    
    /**
     * 从文档中提取向量嵌入
     */
    @SuppressWarnings("unchecked")
    private List<Float> extractEmbeddingFromDocument(Document doc) {
        if (doc.getMetadata().containsKey("embedding")) {
            Object embeddingObj = doc.getMetadata().get("embedding");
            if (embeddingObj instanceof List) {
                return (List<Float>) embeddingObj;
            } else if (embeddingObj instanceof String) {
                // 处理JSON字符串格式的嵌入向量
                try {
                    return JSON.parseArray((String) embeddingObj, Float.class);
                } catch (Exception e) {
                    log.warn("解析嵌入向量失败: {}", embeddingObj);
                }
            }
        }
        
        // 如果没有找到嵌入向量，生成随机向量（临时解决方案）
        return generateRandomEmbedding();
    }
    
    /**
     * 从查询字符串创建查询向量
     */
    private List<Float> createQueryEmbedding(String query) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }
        
        // 临时方案：基于查询字符串生成伪随机向量
        // 实际应用中应该调用嵌入模型API
        return generateQueryBasedEmbedding(query);
    }
    
    /**
     * 生成基于查询的向量嵌入
     */
    private List<Float> generateQueryBasedEmbedding(String query) {
        List<Float> embedding = new ArrayList<>(VECTOR_DIMENSION);
        Random random = new Random(query.hashCode());
        
        for (int i = 0; i < VECTOR_DIMENSION; i++) {
            embedding.add(random.nextFloat());
        }
        
        return embedding;
    }
    
    /**
     * 生成随机嵌入向量（用于测试）
     */
    private List<Float> generateRandomEmbedding() {
        List<Float> embedding = new ArrayList<>(VECTOR_DIMENSION);
        Random random = new Random();
        
        for (int i = 0; i < VECTOR_DIMENSION; i++) {
            embedding.add(random.nextFloat());
        }
        
        return embedding;
    }
    
    /**
     * 计算相似度分数
     */
    private List<ScoredDocument> calculateSimilarityScores(List<Float> queryEmbedding) {
        List<ScoredDocument> scoredDocs = new ArrayList<>();
        
        for (VectorDocument doc : DOCUMENT_LIST) {
            if (doc.getEmbedding() != null && !doc.getEmbedding().isEmpty()) {
                double similarity = calculateCosineSimilarity(queryEmbedding, doc.getEmbedding());
                scoredDocs.add(new ScoredDocument(doc, similarity));
            }
        }
        
        // 按相似度降序排序
        return scoredDocs.stream()
            .sorted((a, b) -> Double.compare(b.similarity, a.similarity))
            .collect(Collectors.toList());
    }
    
    /**
     * 计算余弦相似度
     */
    private double calculateCosineSimilarity(List<Float> vec1, List<Float> vec2) {
        if (vec1.size() != vec2.size()) {
            throw new IllegalArgumentException("向量维度不匹配");
        }
        
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (int i = 0; i < vec1.size(); i++) {
            float v1 = vec1.get(i);
            float v2 = vec2.get(i);
            
            dotProduct += v1 * v2;
            norm1 += v1 * v1;
            norm2 += v2 * v2;
        }
        
        double denominator = Math.sqrt(norm1) * Math.sqrt(norm2);
        return denominator == 0 ? 0.0 : dotProduct / denominator;
    }
    
    /**
     * 将向量文档转换为 Document 对象
     */
    private Document convertToDocument(ScoredDocument scoredDoc) {
        VectorDocument vectorDoc = scoredDoc.document;
        
        if (vectorDoc == null) {
            return null;
        }
        
        // 创建文档元数据并添加相似度分数
        Map<String, Object> metadata = new HashMap<>(vectorDoc.getMetadata());
        metadata.put("score", scoredDoc.similarity);
        
        return new Document(
            vectorDoc.getContent(),
            metadata
        );
    }

    @Override
    public int getDocumentCount() {
        return DOCUMENT_LIST.size();
    }
    
    @Override
    public void clearAllDocuments() {
        DOCUMENT_LIST.clear();
        DOCUMENT_MAP.clear();
        log.info("向量存储已清空");
    }
    
    /**
     * 带相似度分数的文档内部类
     */
    private static class ScoredDocument {
        final VectorDocument document;
        final double similarity;
        
        ScoredDocument(VectorDocument document, double similarity) {
            this.document = document;
            this.similarity = similarity;
        }
    }
}
