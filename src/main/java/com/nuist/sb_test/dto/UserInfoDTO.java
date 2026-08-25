package com.nuist.sb_test.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserInfoDTO {
    private String name;// 姓名
    private Integer age;// 年龄(尽量不要使用基本数据类型)
    private String email; // 邮箱
    private String phone; // 手机号
    private List<String> hobbies; // 爱好列表
    private String address;// 地址
    @Data
    private static class Address{
        private String city;// 城市
        private String street;// 街道
        private String zipCode; // 邮政编码
    }
}