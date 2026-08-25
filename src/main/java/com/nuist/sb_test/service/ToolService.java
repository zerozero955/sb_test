package com.nuist.sb_test.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ToolService {
    // 引入聊天客户端
    private final ChatClient chatClient;

    public ToolService(ChatClient.Builder builder) {
        this.chatClient = builder.
                defaultSystem("你是一个智能助手,善于使用各种工具帮用户解决问题")
                .build();
    }

    public String callWithSingleTools(String query, String toolName) {
        // 在请求发送给大模型之前 user(query) 设置用户的问题
        // toolNames方法 用来绑定工具的函数的名称
        return chatClient.prompt().user(query).toolNames(toolName).call().content();
    }

    // 让 AI自动选择合适的工具
    // String ... toolNames java中特有的参数声明方式 可以接受任意数量的参数 最终将所有参数封装为一个数组
    public String callWithMultipleTools(String query, String... toolNames) {
        return chatClient.prompt().user(query).toolNames(toolNames).call().content();
    }

}