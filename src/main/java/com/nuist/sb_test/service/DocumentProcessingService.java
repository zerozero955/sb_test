package com.nuist.sb_test.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/*
 *  负责将原始文档拆分为适合向量化的文本块(chunk)
 *  不同的分块策略
 * 1.固定大小分块 按照字符数均匀切分 实现简单
 * 2.语义分块 按段落/句子分块 保证语义的完整性
 * 3.重叠分块 相邻块之间有重叠 避免断章取义
 *
 * */
@Service
public class DocumentProcessingService {
    // 示例 content内容 用来结束chunkByParagraph的作用
//    默认分块大小(字符数)
    private static final int DEFAULT_CHUNK_SIZE = 500;
    //    默认重叠大小(字符数) 为了保证每一个块的语义完整性,每一个块允许适当的冗余存储之前块的数据
    private static final int DEFAULT_OVERLAP = 50;
    // 编写一个简单的正则表达式 用于判断和区分分句
    private static final Pattern SENTENCE_PATTERN =
            Pattern.compile("[。！？；\\n](?!\\s*[。！？；\\n])");

    //    将文档按照段落进行分块 按照段落+自然句 作为分块的边界 保留语句的完整语义
    public List<String> chunkByParagraph(String content, int chunkSize, int overlap) {
        // 准备一个集合 用于存放后面切分生成的块
        List<String> chunks = new ArrayList<>();
        // 以空行做为段落分隔符进行切分
        String[] paragraphs = content.split("\\n\\s*\\n");
        // 创建一个字符串对象 用于后续的拼接
        StringBuilder currentChunk = new StringBuilder();
        // 遍历文档内容
        for (String paragraph : paragraphs) {
            // 对当前遍历的段落进行两边多余空格的去除(文本中间的空格并不会被去除)
            String trimmed = paragraph.trim();
            if (trimmed.isEmpty()) {
                // 如果发现是空段落 则直接跳过本次循环 进入下次
                continue;
            }
            // 当前块如果超出上限的时候 先获取上一块 再开启新块
            if (currentChunk.length() + trimmed.length() > chunkSize &&
                    currentChunk.length() > 0) {
                chunks.add(currentChunk.toString().trim());
                // 重叠处理 保留上一个块末尾的overlap字符
                String overlapText = currentChunk.length() > overlap ?
                        currentChunk.substring(currentChunk.length() - overlap) :
                        currentChunk.toString();
                currentChunk = new StringBuilder(overlapText);
            }
            // 段落如果不是首段 则需要避免拼接段落后粘黏
            if (currentChunk.length() > 0) {
                currentChunk.append("\n");
            }
            currentChunk.append(trimmed);
        }
        // 循环遍历结束 单独写入最后一个块
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }
        return chunks;
    }

    /**
     * 按照固定大小分块(适用于无格式文本)  pdf,或者是无段落结构的文本
     *
     * @param content   原始文档内容
     * @param chunkSize 目标分块大小
     * @param overlap   相邻块的重叠大小
     * @return
     */
    public List<String> chunkBySize(String content, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < content.length()) {
            int end = Math.min(start + chunkSize, content.length());
            // 尽量保证在句子边界进行阶段
            if (end < content.length()) {
                int lastSentenceEnd = content.lastIndexOf("。", end);
                if (lastSentenceEnd > start + chunkSize / 2) {
                    end = lastSentenceEnd + 1;
                }
            }
            chunks.add(content.substring(start, end));
            // 移动窗口 让一个下个块在截取的时候回退overlap个字符 实现块的数据重叠
            start = end - overlap;
            if (start < 0) start = 0;
        }
        return chunks;
    }

    /** 清洗文档内容,压缩连续空行与多余空格
     * @param content 原始文档内容(可能为null)
     * @return 清洗后的文本
     */
    public String clean(String content){
        if (content == null) return "";
        return content
                .replace("\r\n","\n")
                .replace("\r","\n")
                // \\n{3,} 至少匹配3次或更多的换行
                .replaceAll("\\n{3,}","\n\n")
                // 将两个或两个以上的连续空格 替换为一个空格
                .replaceAll(" {2,}", " ");
    }

    /** 在没有指定参数的情况下 使用默认分块(段落分块+默认参数)
     * 在java中这是一种代码复用的体现
     * 很多时候 我们不需要弄清楚所有代码的底层实现
     * 更多的时候掌握 方法做什么,参数传什么,最终返回什么 业务逻辑比代码实现重要
     * 这就是面向对象思想
     * @param content
     * @return
     */
    public List<String> chunk(String content){
        return chunkByParagraph(content,DEFAULT_CHUNK_SIZE,DEFAULT_OVERLAP);
    }
}