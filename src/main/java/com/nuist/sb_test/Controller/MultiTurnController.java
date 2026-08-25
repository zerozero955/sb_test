package com.nuist.sb_test.Controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class MultiTurnController {
    private final ChatClient chatClient;

    public MultiTurnController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    /*
 将请求体逐条转换为SpringAI消息对象 完整保留多轮历史记录
 这里只是简单的多轮会话实现(历史记录会被覆盖)
* */
    @PostMapping("/chat/multi")
    public String chatMulti(@RequestBody List<MessageDTO> messages) {
        // 准备一个存放Message的集合
        List<Message> messageList = new ArrayList<>();
        // 遍历消息 从中提取内容
        for (MessageDTO msg : messages) {
            switch (msg.role()) {
                case "system" -> messageList.add(new SystemMessage(msg.content()));
                case "assistant" -> messageList.add(new AssistantMessage(msg.content()));
                default -> messageList.add(new UserMessage(msg.content));
            }
        }
        return chatClient.prompt()
                .messages(messageList)
                .call()
                .content();
    }


    record MessageDTO(String role, String content) {
    }
}