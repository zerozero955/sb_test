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
    //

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

    // 负责捕获异常并记录日志 不阻断主线程
    private void syncMysqlToMilvusWithlog(Runnable action, String desc) {
        try {
            action.run();
        } catch (Exception e) {
            // 失败这里不做其他处理 只做警告
            log.error("{}失败：{},可稍后调用 /syncToMilvus 进行全量恢复",desc,e.getMessage());
        }

    }

    @Override
    public void delete(String faqId) {
        // 判断faqId是否为空 为空则抛出异常
        if (!StringUtils.hasText(faqId)){
            throw new RuntimeException("faqId不能为空");
        }
        // 1.从Mysql删除
        int rows = faqMapper.deleteById(faqId);
        if (rows == 0){
            // 返回行数为0 说明删除的记录不存在 则抛出异常
            throw new RuntimeException("删除的记录不存在");
        }
        // 2.从Milvus中删除向量
        syncMysqlToMilvusWithlog(() -> deleteFaqVector(faqId), "删除FAQ向量同步");
    }

    // mysql和milvus同步更新
    @Override
    public void updateFaq(Faq faq) {
        if (!StringUtils.hasText(faq.getId())){
            throw new RuntimeException("faqId不能为空");
        }
        // 1 先检查对应id的faq数据在数据库中是否存在
        // 在进行业务操作的时候,更新之前必须先查询,确保更新的数据存在
        Faq existing = faqMapper.selectById(faq.getId());
        if (existing == null){
            throw new RuntimeException("更新的记录不存在");
        }
        // 2.更新mysql
        faqMapper.updateById(faq);
        // 3.同步到Milvus 同步的时候 milvus中不支持修改向量
        syncMysqlToMilvusWithlog(() -> {
            deleteFaqVector(faq.getId()); // 先删除旧向量
            insertFaqToMilvus(faq); // 再添加新向量 用先删后增的方式实现修改向量
        }, "更新 FAQ向量同步");
        log.info("更新 FAQ: id={},question={}",faq.getId(),faq.getQuestion());
    }

// limit 0,5 // 假设 五行一页 查询第三页  page=3// limit 10,5
    @Override
    public List<Faq> getFaqByPage(int page, int size, Integer categoryId, String keyword) {
        // 根据方法接受参数中的page页码 计算出limit的起始offset值
        int offset = (page - 1) * size;
        return faqMapper.selectByPage(offset,size,categoryId,keyword);
    }

    @Override
    public int countFaq(Integer categoryId, String keyword) {
        return faqMapper.count(categoryId, keyword);
    }

    @Override
    public Faq getFaqById(String faqId) {
        if (!StringUtils.hasText(faqId)){
            throw new RuntimeException("faqId不能为空");
        }
        return faqMapper.selectById(faqId);
    }

    @Override
    public void syncMysqlToVector() {
        // 1 为了保证数据的绝对同步 先清除Mivlus中的原有向量数据
        cleanupAllFaqVectors();
        // 2.进行数据重建 但是需要考虑数据量大小 分批重建
        int pageSize = 100;
        int total = faqMapper.count(null,null);
        // 计算总页数  53 10 6    // 53 + 10 -1 / 10 = 6
        int totalPages = (total + pageSize -1)/pageSize;
        log.info("开始全量同步FAQ到Milvus,一共{}条数据,分{}批",total,totalPages);
        for (int page = 1;page<=totalPages;page++){
            int offset = (page - 1) * pageSize;
            List<Faq> faqs = faqMapper.selectByPage(offset,pageSize,null,null);
            for (Faq faq:faqs){
                insertFaqToMilvus(faq);
            }
            log.info("同步进度:{}/{} 页",page,totalPages);
        }
        log.info("FAQ数据同步完成");
    }
}
