package com.nuist.sb_test.common;

// 限制用户只能使用指定的错误码
public enum ErrorCode {
    SUCCESS(200, "成功"),
    FAIL(500,"失败"),
    FAQ_NOT_FOUND(404, "问题未找到"),
    PARAMETER_ERROR(100,"参数错误"),
    FAQ_COTENT_EMPTY(103,"问题和答案不能为空"),
    SENSITIVE_WORD_FORMAT_ERROR(104,"敏感词类型必须是deny或allow");

    private final Integer code;
    private final String message;


    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }


}