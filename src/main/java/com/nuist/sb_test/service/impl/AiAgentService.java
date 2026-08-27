package com.nuist.sb_test.service.impl;

import com.github.houbb.sensitive.word.bs.SensitiveWordBs;
import com.nuist.sb_test.entity.Faq;
import com.nuist.sb_test.mapper.FaqMapper;
import com.nuist.sb_test.service.IAiAgentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;


@Service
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

    /** 通过LLM生成回答
     *  将milvus中检索到的FAQ知识注入到系统提示词中
     *  并要求LLM 只能基于注入内容进行回答 从源头避免幻觉问题
     * @param question 用户问题
     * @return LLM生成的回答
     */
    private String generateAiResponse(String question){
        // 检索知识库上下文并注入Prompt
        String knowledge = buildKnowledgeContext(question);
        // 渲染Prompt模板 里面会传入两个参数：question和knowledge
        PromptTemplate promptTemplate = new PromptTemplate(prompt);
        String resolvedPrompt = promptTemplate.render(
                Map.of(
                        "current_date", LocalDate.now(),
                        "knowledge", knowledge
                )
        );
        // 调用LLM 会话记忆之前已经在 AppConfig中配置使用 如果重复添加
        // 会导致每条消息都会被添加两次 浪费token且记忆失真
        return chatClient
                .prompt()
                .system(resolvedPrompt)
                .user(question)
                .call()
                .content();
    }

    /** 从Milvus检索与问题相关的FAQ知识库内容 并拼接为LLM所需要的上下文
     * @param question 用户问题
     * @return 知识库上下文文本
     */
    private String buildKnowledgeContext(String question){
        // 为了让LLM有机会基于相关FAQ进行作答 这里设置了更宽松的topK和相似度阈值
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(3)
                .similarityThreshold(0.5D)
                .build();
        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        if (documents.isEmpty()){
            return "(无)";
        }
        StringBuilder sb = new StringBuilder();
        for (Document doc:documents){
            // 借助文档id 反查mysql获取完整的FAQ信息
            Faq faq = faqMapper.selectById(doc.getId().toString());
            if (faq!=null && StringUtils.hasText(faq.getQuestion())&& StringUtils.hasText(faq.getAnswer())){
                sb.append("Q:").append(faq.getQuestion()).append("\nA:").append(faq.getAnswer()).append("\n\n");
            }
        }
        //  如果没有可用上下文的时候返回无 由System Prompt引导LLM如实购置
        return sb.length() == 0 ?"(无)":sb.toString().trim();
    }


    /** AI聊天主业务方法 三级处理
     * 第一级 敏感词监测
     * 第二级 FAQ 精确语义检索
     * 第三级 宽松检索(降低相似度阈值)
     * @param question
     * @return
     */
    @Override
    public String chat(String question) {
        // 第一层 敏感词监测
        boolean hasSensitive = sensitiveWordBs.contains(question);
        if (hasSensitive){
            log.warn("用户问题包含敏感词：{},问题被拦截", question);
            return "您的问题包含不当内容,AI客服暂时无法回答,请你换一种方式回答";
        }
        // 第二层 FAQ语义检索精准命中了
        Faq matcedFaq = searchFAQByVector(question);
        if (matcedFaq!=null){
            log.info("FAQ 匹配成功:id={},question={}", matcedFaq.getId(), matcedFaq.getQuestion());
            return matcedFaq.getAnswer();
        }
        // 第三层 如果faq信息为空 意味着rag检索没有命中 降低阈值 提高topk 重新检索
        return generateAiResponse(question);
    }
}