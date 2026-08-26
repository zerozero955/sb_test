package com.nuist.sb_test.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

// 订单实体类 用于对应数据库 t_order 表
// 用于后续的Funciton calling的订单查询功能
@Data // 生成getter和setter方法
@NoArgsConstructor // 生成无参构造方法
@AllArgsConstructor // 生成全参数构造方法
@Builder // 借助构造者模式部分修改对象的成员变量
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String orderNo;
    private String productName;
    private Double amount;
    private String status;// 待发货/配送中/已签收/待支付/已退货
    private String createTime;
}
