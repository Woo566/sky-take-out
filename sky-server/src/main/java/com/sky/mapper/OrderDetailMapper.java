package com.sky.mapper;

import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderDetailMapper {
    //新增订单详情
    void insertBatch(List<OrderDetail> orderDetailList);

    //根据订单id查询订单详情列表
    @Select("select * from order_detail where order_id = #{orderId}")
    List<OrderDetail> selectByOrderId(Long orderId);

    //根据订单id列表查询订单详情列表
    List<OrderDetail> selectByOrderIds(@Param("orderIds") List<Long> orderIds);
}