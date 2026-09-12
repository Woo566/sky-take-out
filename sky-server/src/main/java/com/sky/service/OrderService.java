package com.sky.service;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;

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

    //取消订单
    void cancel(Long id);

    //完成订单
    void complete(Long id);

    //接单
    void confirm(Long id);


    //拒单
    void reject(Long id, String rejectReason);

    //取消订单
    void cancel(Long id, String cancelReason);

    //再来一单
    void repetition(Long id);

    //派送订单
    void delivery(Long id);

    //查询订单详情
    OrderVO getDetail(Long id);

    //各个状态的订单数量统计
    OrderStatisticsVO statistics();
}