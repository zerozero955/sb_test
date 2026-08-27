package com.nuist.sb_test.service.impl;

import com.github.houbb.sensitive.word.bs.SensitiveWordBs;
import com.nuist.sb_test.common.ErrorCode;
import com.nuist.sb_test.entity.SensitiveWord;
import com.nuist.sb_test.exception.BusinessException;
import com.nuist.sb_test.mapper.SensitiveWordMapper;
import com.nuist.sb_test.service.ISensitiveWordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SensitiveWordServiceImpl implements ISensitiveWordService {
    private static final Logger log = LoggerFactory.getLogger(SensitiveWordServiceImpl.class);
    private final SensitiveWordMapper sensitiveWordMapper;
    private final SensitiveWordBs sensitiveWordBs;

    //    构造注入
    public SensitiveWordServiceImpl(SensitiveWordMapper sensitiveWordMapper, SensitiveWordBs sensitiveWordBs) {
        this.sensitiveWordMapper = sensitiveWordMapper;
        this.sensitiveWordBs = sensitiveWordBs;
    }

    @Override
    public void addSensitiveWord(SensitiveWord sensitiveWord) {
        // 1.将添加的敏感词写到mysql进行持久化
        sensitiveWordMapper.insert(sensitiveWord);
        // 2.同步内存词库 按类型分别加入黑名单/白名单中
        if (StringUtils.hasText(sensitiveWord.getType()) && "deny".equals(sensitiveWord.getType())) {
            sensitiveWordBs.addWord(sensitiveWord.getWord());
            log.info("添加敏感词到黑名单库：{}", sensitiveWord.getWord());
        } else if (StringUtils.hasText(sensitiveWord.getType()) && "allow".equals(sensitiveWord.getType())) {
            sensitiveWordBs.addWordAllow(sensitiveWord.getWord());
            log.info("添加敏感词到白名单库：{}", sensitiveWord.getWord());
        }
    }

    @Override
    public void deleteSensitiveWord(Long id) {
        // 1 根据id查询 确认存在再删除 不存在则抛出业务异常
        SensitiveWord sensitiveWord = sensitiveWordMapper.selectById(id);
        if (sensitiveWord == null) {
            throw new BusinessException(ErrorCode.FAIL.getCode(), "敏感词不存在");
        }
        // 2.根据id从mysql删除该敏感词
        sensitiveWordMapper.deleteById(id);
        // 3.从内存词库中移除该敏感词
        if (StringUtils.hasText(sensitiveWord.getType()) && "deny".equals(sensitiveWord.getType())) {
            sensitiveWordBs.removeWord(sensitiveWord.getWord());
            log.info("移除黑名单词:{}", sensitiveWord.getWord());
        } else if (StringUtils.hasText(sensitiveWord.getType()) && "allow".equals(sensitiveWord.getType())) {
            sensitiveWordBs.removeWordAllow(sensitiveWord.getWord());
            log.info("移除白名单词:{}", sensitiveWord.getWord());
        }
    }

    @Override
    public List<SensitiveWord> findSensitiveWords(int page, int size, String word, String type) {
        int offset = (page - 1) * size;
        return sensitiveWordMapper.selectByPage(offset, size, word, type);
    }

    @Override
    public int countSensitiveWords(String word, String type) {
        return sensitiveWordMapper.countByCondition(word, type);
    }
}