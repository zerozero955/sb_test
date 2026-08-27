package com.nuist.sb_test.config;

import com.nuist.sb_test.service.OrderService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@SpringBootConfiguration
@ComponentScan(basePackages = "com.nuist.sb_test")
public class AppConfig {
    private final ChatModel chatModel;
    private final ChatMemory chatMemory;
    private final OrderService orderService;
    // 构造注入
    public AppConfig(ChatModel chatModel, ChatMemory chatMemory, OrderService orderService) {
        this.chatModel = chatModel;
        this.chatMemory = chatMemory;
        this.orderService = orderService;
    }

    @Bean
    public ChatClient chatClient(){
        return ChatClient.builder(chatModel)
                .defaultOptions(
                        ToolCallingChatOptions.builder()
                                .temperature(0.3D) // 设置模型温度为0.3 让回答更加严谨
                                .build()
                )
                .defaultTools(orderService) // 将orderService所有带@Tool注解的方法暴露给agent 提供调用
                .defaultAdvisors(SimpleLoggerAdvisor.builder().build()) // 设置默认分析过程日志
                .defaultAdvisors(PromptChatMemoryAdvisor.builder(chatMemory).build()) // 多轮对话记忆
                .build();
    }
}