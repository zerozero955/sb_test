package com.nuist.sb_test.service.impl;


import com.nuist.sb_test.entity.Faq;
import com.nuist.sb_test.mapper.FaqMapper;
import com.nuist.sb_test.service.IFaqService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FaqServiceImpl implements IFaqService {
    // 日志打印对象
    private static final Logger log = LoggerFactory.getLogger(FaqServiceImpl.class);
    private final FaqMapper faqMapper;
    private final VectorStore vectorStore;

    // 构造注入
    public FaqServiceImpl(FaqMapper faqMapper,
                          VectorStore vectorStore) {
        this.faqMapper = faqMapper;
        this.vectorStore = vectorStore;
    }

    @Override
    public void add(Faq faq) {
        // 参数校验 问题和答案数值都不可以为空
        if (!StringUtils.hasText(faq.getQuestion()) || !StringUtils.hasText(faq.getAnswer())) {
            throw new RuntimeException("问题或答案不能为空");
        }
        // 实际业务场景中 数字id可能无法保证唯一性 企业会使用UUID作为数据的主键
        if (!StringUtils.hasText(faq.getId())) {
            faq.setId(UUID.randomUUID().toString().replace("-", ""));
        }
        // 设置默认faq状态为启用
        if (faq.getStatus() == null) {
            faq.setStatus(1);
        }
        // 默认faq命中次数
        if (faq.getUseCount() == null) {
            faq.setUseCount(0);
        }
        // 1.将faq存入到mysql数据库中
        faqMapper.insert(faq);
        // 2.尽可能同步到Milvus数据库中
        // TODO 该方法还没写 一会回头来写
        syncMysqlToMilvusWithlog(() -> insertFaqToMilvus(faq), "新增FAQ向量同步");
        // 3.日志打印
        log.info("新增FAQ:id={},question={}", faq.getId(), faq.getQuestion());
    }

    // 私有辅助方法

    // 将FAQ数据插入到Milvus向量数据库中
    private void insertFaqToMilvus(Faq faq) {
        // 准备一个map 用于封装数据
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("faq_id", faq.getId());
        metadata.put("category_id", faq.getCategoryId());
        metadata.put("question", faq.getQuestion());
        metadata.put("answer", faq.getAnswer());
        // 封装Milvus能够识别的Document对象结构
        Document document = new Document(faq.getId(), faq.getQuestion(), metadata);
        // 将文档数据存入向量数据库 Milvus中
        vectorStore.add(List.of(document));
    }

    // 从milvus中删除指定的faq向量(根据id删除)
    private void deleteFaqVector(String faqId) {
        vectorStore.delete(List.of(faqId));
    }

    // 删除Milvus集合中所有的FAQ向量(metadata中必须包含faq_id的记录)
    private void cleanupAllFaqVectors() {
        try {
            // FilterExpressionBuilder 过滤表达式 faq_id 非空就视为FAQ向量
            vectorStore.delete(new FilterExpressionBuilder()
                    .ne("faq_id", "")
                    .build()
            );
            log.info("已经清理Milvus中的所有数据");
        } catch (Exception e) {
            log.error("清理 Milvus FAQ向量异常:{}", e.getMessage());
        }
    }

    @Override
    public void delete(String faqId) {

    }

    @Override
    public void updateFaq(Faq faq) {

    }

    @Override
    public List<Faq> getFaqByPage(int page, int size, Integer categoryId, String keyword) {
        return List.of();
    }

    @Override
    public int countFaq(Integer categoryId, String keyword) {
        return 0;
    }

    @Override
    public Faq getFaqById(String faqId) {
        return null;
    }

    @Override
    public void syncMysqlToVector() {

    }
}