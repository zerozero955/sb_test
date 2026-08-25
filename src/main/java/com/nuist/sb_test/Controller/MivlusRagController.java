package com.nuist.sb_test.Controller;

import com.nuist.sb_test.service.MilvusRagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/ai/rag/milvus")
public class MivlusRagController {
    // 引入刚才所写的RagService
    private final MilvusRagService ragService;

    public MivlusRagController(MilvusRagService ragService) {
        this.ragService = ragService;
    }

    /**
     * 文档上传接口 接受上传的文档并写入到向量数据库中
     *
     * @param file 上传的文档文件
     * @return 上传的处理结果(成功则返回分块数量 失败返回错误信息)
     */
    // http://localhost:8080/ai/rag/milvus/upload
    @PostMapping("/upload")
    public String uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            int chunks = ragService.uploadDocument(file);
            return "文档上传成功,已处理为" + chunks + "个分块";
        } catch (IOException e) {
            return "文档上传失败:" + e.getMessage();
        }
    }

    /** RAG 问答接口 基于知识库内容回答用户问题
     * @param question 用户问题
     * @param topK 检索返回的相似文档数量(默认为3)
     * @return AI基于知识库完成的回答
     */
    @GetMapping("/ask")
    public String ask(@RequestParam("question") String question,
                      @RequestParam(value = "topK", defaultValue = "3") int topK) {
        return ragService.ask(question, topK);
    }
}