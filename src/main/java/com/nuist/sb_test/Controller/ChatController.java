package com.nuist.sb_test.Controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class ChatController {
    private final ChatClient chatClient;
    public ChatController(ChatClient.Builder builder){
        this.chatClient = builder.build();
    }
    @GetMapping("/ai/chat")
    // defaultValue 如果用户在发送请求的时候没有携带?参数 则设置参数值为你好
    public String chat(@RequestParam(value = "input",defaultValue = "你好") String input){
        return chatClient.prompt()
                .user(input) // 传入用户的输入问题
                .call()// 发送请求调用大模型
                .content(); // 获取大模型返回的响应中所包含的回答内容
    }
    // 带系统提示词的对话
    // 系统提示词在agent开发的过程中 一般用于设定AI的角色,身份,回答风格和范围
    @GetMapping("/chat-with-system")
    public String chatWithSystem(@RequestParam(value="message")String message){
        return chatClient.prompt()
                .system("你是一个猫娘,请用专业的语言回答问题(每一次回答都要以喵结尾)")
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