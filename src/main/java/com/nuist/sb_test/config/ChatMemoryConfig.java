package com.nuist.sb_test.config;

import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// 使用InMemoryChatMemory 基于内存保存会话记忆 重启之后记忆会丢失
@Configuration
public class ChatMemoryConfig {
    // 将当前方法的返回值注册为Spring Bean，后续使用的时候 无需new对象 可以从spring直接获取使用
    @Bean
    public InMemoryChatMemoryRepository inMemoryChatMemory() {
        return new InMemoryChatMemoryRepository();
    }
}
