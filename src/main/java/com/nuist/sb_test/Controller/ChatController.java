package com.nuist.sb_test.Controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
public class ChatController {
    private final ChatClient chatClient;
    private final InMemoryChatMemoryRepository chatMemory;

    // 标准的Spring的构造注入 是Spring官方推荐的对象创建方式
    public ChatController(ChatClient.Builder builder, InMemoryChatMemoryRepository chatMemory) {
        this.chatClient = builder.build();
        this.chatMemory = chatMemory;
    }

    /**
     * 带多轮会话记忆的接口
     *
     * @param sessionid 会话id(用来区分用户身份 实现会话隔离)
     * @param message   用户发送的消息
     * @return AI基于完整历史上下文所生成的回答
     */
    @GetMapping("/ai/memory/chat")
    public String chatWithMemory(@RequestParam String sessionid,
                                 @RequestParam String message) {
        // 1.保存用户的信息 该方法需要提供用户的id 和用户所发送的消息
        chatMemory.saveAll(sessionid, List.of(new UserMessage(message)));
        // 2.指定获取的历史消息
        var history = chatMemory.findByConversationId(sessionid);
        // 3.构建带历史会话记录的prompt
        String response = chatClient.prompt()
                .messages(history)
                .call()
                .content();
        // 4.保存本轮的AI回复内容
        chatMemory.saveAll(sessionid,List.of(new AssistantMessage(response)));
        // 5.返回回复消息
        return response;

    }


    @GetMapping("/ai/chat")
    // defaultValue 如果用户在发送请求的时候没有携带?参数 则设置参数值为你好
    public String chat(@RequestParam(value = "input", defaultValue = "你好") String input) {
        return chatClient.prompt()
                .user(input) // 传入用户的输入问题
                .call()// 发送请求调用大模型
                .content(); // 获取大模型返回的响应中所包含的回答内容
    }

    // 带系统提示词的对话
    // 系统提示词在agent开发的过程中 一般用于设定AI的角色,身份,回答风格和范围
    @GetMapping("/chat-with-system")
    public String chatWithSystem(@RequestParam(value = "message") String message) {
        return chatClient.prompt()
                .system("你是一个喜欢牢大(科比)的java开发高手,请用专业的语言回答问题(每一次回答都要以what can i say结尾)")
                .user(message)
                .call()
                .content();
    }

    // SSE 流式响应 适合长文本生成(当大模型回答内容较长的时候 后端服务器分段返回回答内容 类似打字机效果)
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam(value = "message") String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }

}