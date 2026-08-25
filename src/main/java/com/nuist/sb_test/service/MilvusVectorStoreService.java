package com.nuist.sb_test.service;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service // 所有的具有业务功能的类都必须添加该注解进行注册
// 核心目标
// 1.将原始文本->向量并导入到Milvus数据库中
// 2.利用相似度算法做文本检索
public class MilvusVectorStoreService {
    private VectorStore vectorStore;

    public MilvusVectorStoreService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * 将文档块批量插入到Milvus中
     *
     * @param chunks     文本块集合
     * @param documentId 文档id(用来表示数据来源)
     */
    public void insertChunks(List<String> chunks, String documentId) {
        // 1.将文本块封装为Milvus能够处理的Document对象
        List<Document> documents = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            // 根据遍历的每一个文档块 新建文档对象
            Document doc = new Document(chunks.get(i), Map.of(
                    "document_id", documentId, // 文档来源id
                    "chunk_index", i // 文档块序号
            ));
            documents.add(doc);
        }
        //2.借助SpringAI提供的VectorStore向量存储对象完成向量插入
        vectorStore.add(documents);
        // 日志打印
        log.info("成功插入{}个文档到Milvus[docId={}]", chunks.size(), documentId);
    }


    /**
     * 相似度检索
     *
     * @param queryText 需要查询的文本(向量化自动完成)
     * @param topK      返回前k个相似度最高的结果
     * @return 搜索结果 包含content和相似度分数
     */
    public List<SearchResult> search(String queryText, int topK) {
        // 1.构建检索请求 由VectorStore自动完成查询文本向量化和相似度检索
        SearchRequest request = SearchRequest.builder()
                .query(queryText)
                .topK(topK)
                .build();
        // 检索并获取检索结果
        List<Document> hits = vectorStore.similaritySearch(request);
        // 2.解析检索结果 MilvusVectorStore会自动将相似度分数写入到 metadata["distance"]中
        List<SearchResult> results = new ArrayList<>();
        // 将检索结果数据解析 将每一个检索结果 封装到一个SearchResult对象中
        // 再把所有解析的SearchResult对象放入到List中 最后返回该List
        for (Document doc : hits) {
            SearchResult searchResult = new SearchResult();
            searchResult.setScore(
                    ((Number) doc.getMetadata().getOrDefault("distance", 0.0)).floatValue());
            searchResult.setContent(doc.getText());
            searchResult.setDocumentId((String) doc.getMetadata().getOrDefault("document_id", ""));
            searchResult.setChunkIndex(
                    ((Number) doc.getMetadata().getOrDefault("chunk_index", -1)).intValue());
            results.add(searchResult);
        }
        return results;
    }

    //    定义一个DTO实体 用来保存向量检索结果
    @Data
    public static class SearchResult {
        private float score; // 相似度分数 0-1
        private String content;//  文档内容
        private String documentId;// 文档id
        private Integer chunkIndex; // 文档块序号
    }

}