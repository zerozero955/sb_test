package com.nuist.sb_test.service;

import com.nuist.sb_test.dto.UserInfoDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

// 将大模型返回的JSON数据转换为我们指定的UserInfoDTO格式
@Service
public class StructuredOutputService {
    private final ChatClient chatClient;

    //     定义有参构造方法 对ChatClient进行初始化
    public StructuredOutputService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    //    从原始文本中提取单个用户信息
    public UserInfoDTO extractUserInfo(String text) {
        return chatClient.prompt()
                .user("请从以下文本中提取用户信息,并以JSON格式进行返回:" + text)
                .call()
                .entity(UserInfoDTO.class);
    }

    // 从原始文本中提取多个用户信息
    public List<UserInfoDTO> extractUserInfoList(String text) {
        return chatClient.prompt()
                .user("请从以下文本中提取所有用户信息,以JSON数组返回:" + text)
                .call()
                .entity(new ParameterizedTypeReference<List<UserInfoDTO>>() {
                });
    }
}