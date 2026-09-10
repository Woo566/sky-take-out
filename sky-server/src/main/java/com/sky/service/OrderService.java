package com.sky.service;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;

public interface OrderService {
    OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO);

    /**
     * 订单支付
     * @param ordersPaymentDTO
     * @return
     */
    OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO);

    //查询订单历史
    PageResult historyOrders(OrdersPageQueryDTO ordersPageQueryDTO);

    //根据条件查询订单
    PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO);

    //订单提醒
    void reminder(Long id);
}