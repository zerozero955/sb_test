package com.nuist.sb_test.service;

import com.nuist.sb_test.entity.Order;
import com.nuist.sb_test.mapper.OrderMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

@Service
public class OrderService {
    private static final Logger log
            = LoggerFactory.getLogger(OrderService.class);
    private final OrderMapper orderMapper;

    public OrderService(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    // @Tool description 用来告诉大模型在什么时候调用该函数
    // @Tool 用来注册工具函数 只有注册的工具函数 AGENT才能够调用
    // @ToolParam 用来描述工具函数参数的作用 告知agent这个参数是做什么的
    @Tool(description = "根据订单编号查询订单信息,输入订单号如AR100 返回该订单的完整信息")
    public Order getOrderByNo(@ToolParam(description = "订单编号,如AR100") String orderNo) {
        // 如果订单编号为空 需要单独处理
        if (!StringUtils.hasText(orderNo)) {
            return null;
        }
        return orderMapper.selectByNo(orderNo);
    }

    @Tool(description = "根据订单状态查询订单列表,状态包括:待发货,配送中,已签收,待支付,已退货等等")
    public List<Order> getOrderByStatus(@ToolParam(description = "订单状态,如:待发货,配送中,已签收") String status) {
        if (!StringUtils.hasText(status)) {
            // 直接返回空集合 避免SQL查询匹配全表数据
            return Collections.emptyList();
        }
        List<Order> orders = orderMapper.selectByStatus(status);
        log.info("查询订单状态为[{}]的订单列表,共[{}]条数据", status, orders.size());
        return orders;
    }
}