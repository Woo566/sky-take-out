package com.sky.mapper;

import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper {
    void insert(Orders orders);

    void insert(OrdersSubmitDTO ordersSubmitDTO);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     * @return
     */
    Orders getByNumber(String orderNumber);

    /**
     * 更新订单信息
     * @param orders
     */
    void update(Orders orders);
}