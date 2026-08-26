package com.nuist.sb_test.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

// ORM概念
// object relation model
// 表 字段 行数据 多行数据
// 类 变量 一个对象 多个对象(通常使用List这样的集合来进行存储)
// mysql字段设计 必须小写 多个单词之间使用下划线间隔
// java中变量遵循驼峰命名法
// 数据库faq表的 category_id字段
//java中应该改成驼峰写法  categoryId
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Faq implements Serializable {
    // 静态常量 用于表示类的版本号
    private static final long serialVersionUID = 1L;
    private String id;
    private Integer categoryId;
    private String question;
    private String answer;
    private Integer status;
    private Integer userCount;
}