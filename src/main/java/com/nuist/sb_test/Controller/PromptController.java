package com.nuist.sb_test.Controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class PromptController {
    private final ChatClient chatClient;
    public PromptController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/prompt")
    public String usePromptTemplate(
            @RequestParam String name,
            @RequestParam String topic
    ){
        String template = "你好,{name}!\n 请你为我介绍一下{topic}的知识";
        // 创建PromptTemplate模板
        PromptTemplate promptTemplate = new PromptTemplate(template);
        // 根据提示词模板创建提示词对象
        Prompt prompt = promptTemplate.create(Map.of("name",name,"topic",topic));
        // 调用大模型并返回大模型回复的内容
        return chatClient.prompt(prompt).call().content();
    }

    @PostMapping("/code-review")
    public String codeReview(@RequestBody Map<String,String> req){
        // 加载我们刚刚所写的code-review.st作为提示词模板
        PromptTemplate promptTemplate = new PromptTemplate(
                new ClassPathResource("prompts/code-review.st")
        );
        // 从用户发来的请求中 提取提示词模板所需要的参数 language 和 code
        // map是java中特殊的存储类型 以key-value键值对方式进行数据存储
        // key具有唯一性 value可以重复
        // map.get(key) 可以根据key获取对应的value
        String language = req.get("language");
        String code = req.get("code");
        // 将获取到的language参数和code参数传递给提示词 替换掉占位符
        Prompt prompt = promptTemplate.create(Map.of(
                "language",language,
                "code",code
        ));
        // 调用大模型并返回大模型回复的内容
        return chatClient.prompt(prompt).call().content();

    }
}