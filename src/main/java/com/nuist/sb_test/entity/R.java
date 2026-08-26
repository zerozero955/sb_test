package com.nuist.sb_test.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class R<T> {
    private Integer code; // 自定义响应码
    private String message;// 后端反馈给前端的消息
    private T data; // 后端在json中存储的要返回给前端的数据

    // ok方法 默认不包含数据
    public static <T> R<T> ok() {
        return new R<>(200, "success", null);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(200, "success", data);
    }

    // 失败方法
    public static <T> R<T> error() {
        return new R<>(500, "error", null);
    }

    public static <T> R<T> error(String message) {
        return new R<>(500, message, null);
    }

}