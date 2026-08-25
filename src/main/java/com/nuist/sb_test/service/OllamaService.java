package com.nuist.sb_test.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;


@Service
public class OllamaService {
    // OLLAMA 大模型地址 一般模式是 localhost:11434
    @Value("http://localhost:11434")
    private String baseUrl;
    // qwen2.5:1.5b
    @Value("deepseek-r1:7b")
    private String defaultModel;
    //   连接超时时间
    private final int connectionTimeout;
    // 读取超时时间
    private final int readTimeout;
    // 最大重试次数
    @Value("3")
    private int maxRetries;
    // 负责将java的对象转换为指定格式的json字符串
    private final ObjectMapper objectMapper;
    // 负责在java中发送http请求
    private final OkHttpClient httpClient;

    /**
     * @param prompt 用户输入的问题
     * @return 大模型回复内容文本
     */
    public String chat(String prompt){
        return chat(prompt,defaultModel);
    }


    /**
     * 使用指定的大模型进行基本对话
     *
     * @param prompt 用户输入的提示词
     * @param model  指定的大模型
     * @return 大模型的回复内容
     */
    public String chat(String prompt, String model) {
        // 定义记录重试次数的变量
        int retires = 0;
        // 定义记录异常(代码运行错误)的变量
        Exception lastException = null;
        // 当记录的请求重试次数小于我们规定的最大重试次数的时候 循环继续
        while (retires <= maxRetries) {
            try {
                // 构建请求体对象
                OllamaChatRequest request = new OllamaChatRequest();
                // 设置模型和提示词
                request.setModel(model);
                request.setMessages(List.of(
                        // 提示词通常有不同的角色
                        // user角色对应的提示词 一般表示用户的问题 举例:java怎么这么难
                        // system角色对应的提示词 一般表示我们对大模型的设定 举例:你是一个精通java的高级工程师
                        new OllamaMessage("user", prompt)
                ));
                // 设定不使用流式回复
                request.setStream(false);
                // LLM中有一个非常重要的参数 叫做温度 温度越高 LLM回答内容就越随机 越抽象 越容易出现AI幻觉
                // 温度越低 回答内容更稳定 更确定 但是会缺乏创造性
                // 设置生成参数
                OllamaOptions options = new OllamaOptions();
                // 设置温度
                options.setTemperature(0.7);
                // 设置预测数量
                options.setNumPredict(2048);
                // 将大模型设置更新到request请求对象中
                request.setOptions(options);
                // 发送http请求
                // 在发送请求的时候 大模型相关的参数需要被封装为一个json对象
                String json = objectMapper.writeValueAsString(request);
                // 构建http请求对象
                Request httpRequest = new Request.Builder()
                        // 定义发送的请求url路径
                        .url(baseUrl + "/api/chat")
                        // 定义请求实体的媒体类型 为json格式
                        .post(RequestBody.create(json, MediaType.parse("application/json")))
                        // 完成请求对象构建
                        .build();
                // 发送http请求并且获取大模型服务器的响应
                try (Response response = httpClient.newCall(httpRequest).execute()) {
                    // 如果响应的状态码不是200 则说明有问题
                    if (!response.isSuccessful()) {
                        throw new IOException("Ollama api错误" + response.code());
                    }
                    // 如果请求发出 并且响应正常 获取响应实体
                    String body = response.body().string();
                    // 将大模型回复的内容封装为OllamaChatResponse对象
                    OllamaChatResponse chatResponse = objectMapper.readValue(body, OllamaChatResponse.class);
                    // 返回大模型回复消息中的文本内容
                    return chatResponse.getMessage().getContent();
                }
            } catch (IOException e) {
                lastException = e;
                // 每当产生错误 重试次数应该自增1
                retires++;
            }
        }
        return "本地模型调用失败,已经重试" + maxRetries + "次,请举手联系管老师查看问题";
    }

    /**
     * 检查Ollama服务是否可用
     *
     * @return
     */
    public boolean isAvailable() {
        try {
            // 构建一个请求 GET 请求发送的路径为 localhost:11434/api/tags
            Request request = new Request.Builder()
                    .url(baseUrl + "/api/tags")
                    .get()
                    .build();
            // 执行请求并获取大模型返回的响应
            try (Response response = httpClient.newCall(request).execute()) {
                // 根据响应状态码是否为200判断服务是否可用
                return response.isSuccessful();
            }
        } catch (IOException e) {
            return false;
        }
    }


    // 通过构造方法完成必要的属性赋值
    // 设定连接超时时间,读取超时时间,json转换对象和负责发送http请求的对象
    public OllamaService(@Value("30") int connectionTimeout,
                         @Value("120") int readTimeout) {
        this.connectionTimeout = connectionTimeout;
        this.readTimeout = readTimeout;
        this.objectMapper = new ObjectMapper();
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(connectionTimeout, TimeUnit.SECONDS)
                .readTimeout(readTimeout, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();
    }

    // 数据模型
    @Data
    static class OllamaChatRequest {
        private String model;
        private List<OllamaMessage> messages;
        private Boolean stream;
        private OllamaOptions options;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    static class OllamaMessage {
        private String role;
        private String content;
    }

    @Data
    static class OllamaOptions {
        @JsonProperty("temperature")
        private Double temperature;
        @JsonProperty("num_predict")
        private Integer numPredict;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class OllamaChatResponse {
        private OllamaMessage message;
    }

}
