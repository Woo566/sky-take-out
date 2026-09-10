package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import com.sky.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    OrderMapper orderMapper;
    @Autowired
    OrderDetailMapper orderDetailMapper;
    @Autowired
    ShoppingCartMapper shoppingCartMapper;
    @Autowired
    AddressBookMapper addressBookMapper;
    @Autowired
    WebSocketServer webSocketServer;

    //下单
    @Transactional(rollbackFor = Exception.class)
    @Override
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        Long userId = BaseContext.getCurrentId();
        //处理异常
        //判断用户地址是否为空
        AddressBook addressBook = addressBookMapper.findById(ordersSubmitDTO.getAddressBookId());
        if (addressBook == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        //判断用户购物车是否为空
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(shoppingCart);
        if (shoppingCartList.isEmpty()) {
            throw new AddressBookBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        //订单表插入
        Orders orders = new Orders();

        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        String address = addressBook.getProvinceName() + addressBook.getCityName() + addressBook.getDistrictName() + addressBook.getDetail();
        orders.setAddress(address);
        orders.setOrderTime(LocalDateTime.now());
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setPayStatus(Orders.UN_PAID);
        orders.setNumber("CXK" + System.currentTimeMillis());
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setUserId(userId);
        orderMapper.insert(orders);
        //订单明细表插入
        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCart shoppingCart1 : shoppingCartList) {
            OrderDetail ordersDetail = new OrderDetail();
            BeanUtils.copyProperties(shoppingCart1, ordersDetail);
            ordersDetail.setOrderId(orders.getId());
            ordersDetail.setDishId(shoppingCart1.getDishId());
            ordersDetail.setSetmealId(shoppingCart1.getSetmealId());
            ordersDetail.setDishFlavor(shoppingCart1.getDishFlavor());
            orderDetailList.add(ordersDetail);
         }
        orderDetailMapper.insertBatch(orderDetailList);
        //清空用户购物车
        shoppingCartMapper.deleteByUserId(userId);
        OrderSubmitVO orderSubmitVO = OrderSubmitVO.builder()
                .id(orders.getId())
                .orderTime(orders.getOrderTime())
                .orderAmount(ordersSubmitDTO.getAmount())
                .orderNumber(orders.getNumber())
                .build();
        return orderSubmitVO;
    }

    /**
     * 订单支付（虚拟支付）
     * 实际项目中会对接微信/支付宝支付接口，这里模拟支付成功的逻辑
     * @param ordersPaymentDTO 支付参数（订单号、支付方式）
     * @return 支付结果VO
     */
    @Override
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) {
        // 根据订单号查询订单
        Orders orders = orderMapper.getByNumber(ordersPaymentDTO.getOrderNumber());

        // 判断订单是否存在
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 调试日志：打印订单实际状态，便于排查问题
        log.info("订单号: {}, 当前状态: {}, 支付状态: {}", orders.getNumber(), orders.getStatus(), orders.getPayStatus());

        // 判断订单状态是否正确（必须是待付款状态才能支付）
        if (!Orders.PENDING_PAYMENT.equals(orders.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        // 虚拟支付：模拟支付成功，直接更新订单状态
        Orders updateOrders = Orders.builder()
                .id(orders.getId())
                .payMethod(ordersPaymentDTO.getPayMethod())   // 设置支付方式
                .payStatus(Orders.PAID)                       // 支付状态改为已支付
                .status(Orders.TO_BE_CONFIRMED)              // 订单状态改为待接单
                .checkoutTime(LocalDateTime.now())           // 设置结账时间
                .build();

        orderMapper.update(updateOrders);

        // 构建虚拟支付的返回结果（模拟微信/支付宝支付参数，前端会根据这些参数调起支付）
        OrderPaymentVO orderPaymentVO = OrderPaymentVO.builder()
                .nonceStr("VIRTUAL_NONCE_STR")           // 随机字符串
                .paySign("VIRTUAL_PAY_SIGN")             // 签名
                .timeStamp(String.valueOf(System.currentTimeMillis() / 1000)) // 时间戳
                .signType("RSA")                         // 签名算法
                .packageStr("prepay_id=VIRTUAL_PREPAY_ID") // 预支付ID
                .estimatedDeliveryTime(orders.getEstimatedDeliveryTime()) // 预计送达时间
                .build();
        // 发送支付成功消息到所有客户端
        Map map = new HashMap<>();
        map.put("type", 1);
        map.put("orderId", orders.getId());
        map.put("content", "订单号：" + orders.getNumber());
        String jsonString = JSON.toJSONString(map);
        webSocketServer.sendToAllClient(jsonString);
        return orderPaymentVO;
    }

    //订单提醒
    @Override
    public void reminder(Long id){
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        Integer payStatus = orders.getPayStatus();
        Integer status = orders.getStatus();
        // 已支付，并且状态是待接单 / 已接单 / 派送中 才允许催单
        if (!Orders.PAID.equals(payStatus) ||
                !(Orders.TO_BE_CONFIRMED.equals(status)
                        || Orders.CONFIRMED.equals(status)
                        || Orders.DELIVERY_IN_PROGRESS.equals(status))) {
            throw new OrderBusinessException("当前订单状态不支持催单");
        }
        Map map = new HashMap<>();
        map.put("type", 0);
        map.put("orderId", id);
        map.put("content", "订单号：" + orders.getNumber());
        String jsonString = JSON.toJSONString(map);
        log.info("发送订单提醒消息: {}", jsonString);
        webSocketServer.sendToAllClient(jsonString);
    }



    //分页查询订单历史
    @Override
    public PageResult historyOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        Long userId = BaseContext.getCurrentId();
        ordersPageQueryDTO.setUserId(userId);
        ordersPageQueryDTO.setStatus(ordersPageQueryDTO.getStatus());
        //分页查询订单历史
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        List<Orders> ordersList = orderMapper.historyOrders(ordersPageQueryDTO);
        Page P = (Page) ordersList;
        List<OrderVO> orderVOS = new ArrayList<>();
        for (Orders orders : ordersList) {
            //查询订单详情
            List<OrderDetail> orderDetailList = orderDetailMapper.selectByOrderId(orders.getId());
            OrderVO orderVO = new OrderVO();
            //查询地址
            AddressBook addressBook = addressBookMapper.findById(orders.getAddressBookId());
            String address = addressBook.getProvinceName() + addressBook.getCityName() + addressBook.getDistrictName() + addressBook.getDetail();
            orderVO.setAddress(address);
            BeanUtils.copyProperties(orders, orderVO);
            orderVO.setOrderDetailList(orderDetailList);
            orderVOS.add(orderVO);
        }
        return new PageResult(P.getTotal(), orderVOS);
    }

    //根据条件查询订单
    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
        //分页查询订单历史
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        List<Orders> ordersList = orderMapper.historyOrders(ordersPageQueryDTO);
        Page P = (Page) ordersList;
        List<OrderVO> orderVOS = new ArrayList<>();
        for (Orders orders : ordersList) {
            //查询订单详情
            List<OrderDetail> orderDetailList = orderDetailMapper.selectByOrderId(orders.getId());
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            orderVO.setOrderDetailList(orderDetailList);
            orderVO.setAddress(orders.getAddress());
            orderVOS.add(orderVO);
        }
        return new PageResult(P.getTotal(), orderVOS);
    }
}