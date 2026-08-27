package com.nuist.sb_test.service.impl;

import com.github.houbb.sensitive.word.bs.SensitiveWordBs;
import com.nuist.sb_test.entity.Faq;
import com.nuist.sb_test.mapper.FaqMapper;
import com.nuist.sb_test.service.IAiAgentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

public class AiAgentService implements IAiAgentService {
    private static final Logger log = LoggerFactory.getLogger(AiAgentService.class);
    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final FaqMapper faqMapper;
    private final SensitiveWordBs sensitiveWordBs;

    // 引入配置文件中所声明的提示词
    @Value("${spring.ai.dashscope.prompt}")
    private String prompt;

    public AiAgentService(ChatClient chatClient,
                          VectorStore vectorStore,
                          FaqMapper faqMapper,
                          SensitiveWordBs sensitiveWordBs){
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.faqMapper = faqMapper;
        this.sensitiveWordBs = sensitiveWordBs;
    }

    private Faq searchFAQByVector(String question){
        // 构建向量搜索请求
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question) // 要检索的向量
                .topK(1) // 截取结果的数量
                .similarityThreshold(0.7D) // 相似度阈值
                .build();
        // 执行向量检索 并获取检索结果
        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        if (documents.isEmpty()){
            return null;
        }
        Document document = documents.get(0);
        // 提取文档的id
        String docId = document.getId().toString();
        // 向量数据库中 faq的id和mysql表中的id是一致的 所以可以借助该id从mysql中查询完整的数据库信息
        Faq faq = faqMapper.selectById(docId);
        // 如果此时找不到Faq信息 说明 milvus和mysql数据不一致 应该报错
        if (faq == null){
            log.warn("Milvus中存在文档但是在mysql中查找不到;docId={}",docId);
            return null;
        }
        // 如果确实查找到了 应该修改该faq的 user_count信息 表示命中次数 后续可以拓展为热度查询
        faqMapper.incrementUseCount(faq.getId());
        return faq;
    }



    @Override
    public String chat(String question) {
        return "";
    }
}