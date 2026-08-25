package com.nuist.sb_test.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;


// 统一rag入口 整合文档处理 向量存储 和检索增强三大功能
// 完整流程
// 用户上传文档-> 清洗 -> 分块
// 分块文本-> Embedding模型进行向量化-> Milvus存储
// 用户提问-> 向量检索并获取检索结果->拼接上下文并将数据发送给LLM进行整合,生成最终回答->返回回答给用户
@Slf4j
@Service
public class MilvusRagService {
    private final ChatClient chatClient;
    private final DocumentProcessingService docService;
    private final MilvusVectorStoreService vectorStoreService;
    public MilvusRagService(ChatClient.Builder builder,
                            DocumentProcessingService docService,
                            MilvusVectorStoreService vectorStoreService){
        this.chatClient = builder
                .defaultSystem("你是一个基于企业知识库的智能助手,请基于提供的文档内容回答问题")
                .build();
        this.docService = docService;
        this.vectorStoreService = vectorStoreService;
    }


    /** 上传文档并写入数据库
     * @param file 上传的文档文件
     * @return 处理的分块数量
     * @throws IOException
     */
    public int uploadDocument(MultipartFile file) throws IOException{
        // 1.读取文档的内容
        // 国内标准编码使用 UTF8 windows默认编码是GBK
        String rawContent = new String(file.getBytes(), StandardCharsets.UTF_8);
        // 2.对上传的文档数据进行清洗
        String cleaned = docService.clean(rawContent);
        // 3.文档分块
        List<String> chunks = docService.chunk(cleaned);
        log.info("文档[{}]被分为{}块",file.getOriginalFilename(),chunks.size());
        // 4.将数据写入到Milvus
        String documentId = file.getOriginalFilename();
        vectorStoreService.insertChunks(chunks, documentId);
        // 5.返回分割的块的数量
        return chunks.size();
    }

    /** RAG文档
     * @param question 用户提出的问题
     * @param topK 检索文档数(保留前K个相似度最高的检索结果)
     * @return AI基于知识库的回答
     */
    public String ask(String question,int topK){
        // 1.向量检索
        List<MilvusVectorStoreService.SearchResult> results =
                vectorStoreService.search(question,topK);
        // 2.构建上下文
        String context = results.stream()
                .map(r->r.getContent())
                .collect(Collectors.joining("\n\n---\n\n"));
        // 3.LLM的提示词增强
        String prompt = String.format("""
                请基于以下知识库内容回答用户问题
                
                知识库内容:
                %s
                
                用户问题:%s
                
                要求:
                1.只使用知识库中的信息回答
                2.如果知识库中没有相关信息,请明确告知
                3.引用相关内容来源
                4.回答要简洁准确
                """,context,question);
        // 4.发送请求给大模型 得到最终大模型返回的回答
        return chatClient.prompt().user(prompt).call().content();
    }
}
