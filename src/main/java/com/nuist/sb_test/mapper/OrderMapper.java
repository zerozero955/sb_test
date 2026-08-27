package com.nuist.sb_test.mapper;

import com.nuist.sb_test.entity.Order;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

// 后续我们会做一个OrderSevice作为agent的工具函数
// 工具函数在查询时候需要调用OrderMapper从数据库获取信息
public interface OrderMapper {
    @Select("""
                select id,order_no,product_name,amount,status,create_time 
                from t_order
                where UPPER(order_no) = UPPER(#{orderNo})
            """)
    Order selectByNo(@Param("orderNo") String orderNo);

    // 根据订单状态模糊查询订单列表
    @Select("""
    select id,order_no,product_name,amount,status,create_time
    from t_order
    where status like concat('%',#{status},'%')
    order by create_time desc
""")
    List<Order> selectByStatus(@Param("status") String status);
}