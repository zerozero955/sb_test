package com.nuist.sb_test.service;

import com.nuist.sb_test.entity.SensitiveWord;

import java.util.List;

public interface ISensitiveWordService {

    // 添加敏感词 同时刷新内存中读取的第三方词库
    void addSensitiveWord(SensitiveWord sensitiveWord);

    // 删除敏感词 同时从内存词库中移除
    void deleteSensitiveWord(Long id);

    // 分页查询敏感词
    List<SensitiveWord> findSensitiveWords(int page,int size,String word,String type);

    // 总数统计
    int countSensitiveWords(String word,String type);
}
