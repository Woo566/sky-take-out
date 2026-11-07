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
import com.sky.vo.OrderStatisticsVO;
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

    /**
     * 用户下单
     * 1. 校验地址簿和购物车是否存在
     * 2. 向订单表插入1条数据
     * 3. 向订单明细表插入多条数据
     * 4. 清空购物车
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        Long userId = BaseContext.getCurrentId();

        // 校验地址簿是否为空
        AddressBook addressBook = addressBookMapper.findById(ordersSubmitDTO.getAddressBookId());
        if (addressBook == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }

        // 校验购物车是否为空
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(shoppingCart);
        if (shoppingCartList.isEmpty()) {
            throw new AddressBookBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        // 向订单表插入1条数据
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

        // 向订单明细表插入多条数据
        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCart cart : shoppingCartList) {
            OrderDetail ordersDetail = new OrderDetail();
            BeanUtils.copyProperties(cart, ordersDetail);
            ordersDetail.setOrderId(orders.getId());
            orderDetailList.add(ordersDetail);
         }
        orderDetailMapper.insertBatch(orderDetailList);

        // 清空购物车
        shoppingCartMapper.deleteByUserId(userId);

        // 封装返回结果
        return OrderSubmitVO.builder()
                .id(orders.getId())
                .orderTime(orders.getOrderTime())
                .orderAmount(ordersSubmitDTO.getAmount())
                .orderNumber(orders.getNumber())
                .build();
    }

    /**
     * 订单支付（虚拟支付）
     * 实际项目中会对接微信/支付宝支付接口，这里模拟支付成功的逻辑
     * 1. 根据订单号查询订单
     * 2. 校验订单状态是否为待付款
     * 3. 更新订单支付状态和订单状态
     * 4. 通过WebSocket向客户端推送支付成功消息
     */
    @Override
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) {
        // 根据订单号查询订单
        Orders orders = orderMapper.getByNumber(ordersPaymentDTO.getOrderNumber());

        // 判断订单是否存在
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        log.info("订单号: {}, 当前状态: {}, 支付状态: {}", orders.getNumber(), orders.getStatus(), orders.getPayStatus());

        // 校验订单状态：必须是待付款状态才能支付
        if (!Orders.PENDING_PAYMENT.equals(orders.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        //TODO 付款

        // 虚拟支付：模拟支付成功，更新订单状态
        Orders updateOrders = Orders.builder()
                .id(orders.getId())
                .payMethod(ordersPaymentDTO.getPayMethod())
                .payStatus(Orders.PAID)
                .status(Orders.TO_BE_CONFIRMED)
                .checkoutTime(LocalDateTime.now())
                .build();
        orderMapper.update(updateOrders);

        // 构建虚拟支付返回结果（模拟微信/支付宝支付参数）
        OrderPaymentVO orderPaymentVO = OrderPaymentVO.builder()
                .nonceStr("VIRTUAL_NONCE_STR")
                .paySign("VIRTUAL_PAY_SIGN")
                .timeStamp(String.valueOf(System.currentTimeMillis() / 1000))
                .signType("RSA")
                .packageStr("prepay_id=VIRTUAL_PREPAY_ID")
                .estimatedDeliveryTime(orders.getEstimatedDeliveryTime())
                .build();

        // 通过WebSocket推送支付成功消息
        Map map = new HashMap<>();
        map.put("type", 1);
        map.put("orderId", orders.getId());
        map.put("content", "订单号：" + orders.getNumber());
        webSocketServer.sendToAllClient(JSON.toJSONString(map));

        return orderPaymentVO;
    }

    /**
     * 订单催单
     * 1. 查询订单是否存在
     * 2. 校验订单已支付且处于可催单状态（待接单/已接单/派送中）
     * 3. 通过WebSocket向商家端推送催单消息
     */
    @Override
    public void reminder(Long id){
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 校验订单状态：已支付且处于待接单/已接单/派送中才可催单
        Integer payStatus = orders.getPayStatus();
        Integer status = orders.getStatus();
        if (!Orders.PAID.equals(payStatus) ||
                !(Orders.TO_BE_CONFIRMED.equals(status)
                        || Orders.CONFIRMED.equals(status)
                        || Orders.DELIVERY_IN_PROGRESS.equals(status))) {
            throw new OrderBusinessException("当前订单状态不支持催单");
        }

        // 通过WebSocket推送催单消息
        Map map = new HashMap<>();
        map.put("type", 0);
        map.put("orderId", id);
        map.put("content", "订单号：" + orders.getNumber());
        log.info("发送订单提醒消息: {}", JSON.toJSONString(map));
        webSocketServer.sendToAllClient(JSON.toJSONString(map));
    }

    /**
     * 分页查询历史订单（用户端）
     * 1. 设置当前用户ID进行数据隔离
     * 2. 使用PageHelper进行分页
     * 3. 批量查询所有订单明细，内存中按orderId分组关联（解决N+1问题）
     * 4. 遍历封装为OrderVO返回
     */
    @Override
    public PageResult historyOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        Long userId = BaseContext.getCurrentId();
        ordersPageQueryDTO.setUserId(userId);

        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        List<Orders> ordersList = orderMapper.historyOrders(ordersPageQueryDTO);
        Page P = (Page) ordersList;

        if (ordersList.isEmpty()) {
            return new PageResult(P.getTotal(), new ArrayList<>());
        }

        List<Long> orderIds = new ArrayList<>();
        for (Orders orders : ordersList) {
            orderIds.add(orders.getId());
        }
        List<OrderDetail> allDetails = orderDetailMapper.selectByOrderIds(orderIds);
        Map<Long, List<OrderDetail>> detailMap = new HashMap<>();
        for (OrderDetail detail : allDetails) {
            detailMap.computeIfAbsent(detail.getOrderId(), k -> new ArrayList<>()).add(detail);
        }

        List<OrderVO> orderVOS = new ArrayList<>();
        for (Orders orders : ordersList) {
            List<OrderDetail> orderDetailList = detailMap.getOrDefault(orders.getId(), new ArrayList<>());
            AddressBook addressBook = addressBookMapper.findById(orders.getAddressBookId());
            String address = addressBook.getProvinceName() + addressBook.getCityName() + addressBook.getDistrictName() + addressBook.getDetail();

            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            orderVO.setAddress(address);
            orderVO.setOrderDetailList(orderDetailList);
            orderVOS.add(orderVO);
        }
        return new PageResult(P.getTotal(), orderVOS);
    }

    /**
     * 订单搜索（管理端）
     * 1. 使用PageHelper按条件分页查询订单
     * 2. 批量查询所有订单明细，内存中按orderId分组关联（解决N+1问题）
     * 3. 将订单明细的菜品名称拼接为orderDishes字符串
     * 4. 封装为OrderVO返回
     */
    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        List<Orders> ordersList = orderMapper.historyOrders(ordersPageQueryDTO);
        Page P = (Page) ordersList;

        if (ordersList.isEmpty()) {
            return new PageResult(P.getTotal(), new ArrayList<>());
        }

        List<Long> orderIds = new ArrayList<>();
        for (Orders orders : ordersList) {
            orderIds.add(orders.getId());
        }
        List<OrderDetail> allDetails = orderDetailMapper.selectByOrderIds(orderIds);
        Map<Long, List<OrderDetail>> detailMap = new HashMap<>();
        for (OrderDetail detail : allDetails) {
            detailMap.computeIfAbsent(detail.getOrderId(), k -> new ArrayList<>()).add(detail);
        }

        List<OrderVO> orderVOS = new ArrayList<>();
        for (Orders orders : ordersList) {
            List<OrderDetail> orderDetailList = detailMap.getOrDefault(orders.getId(), new ArrayList<>());
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            orderVO.setOrderDetailList(orderDetailList);

            StringBuilder sb = new StringBuilder();
            for (OrderDetail detail : orderDetailList) {
                sb.append(detail.getName()).append("x").append(detail.getNumber()).append(",");
            }
            if (sb.length() > 0) {
                sb.deleteCharAt(sb.length() - 1);
            }
            orderVO.setOrderDishes(sb.toString());

            orderVOS.add(orderVO);
        }
        return new PageResult(P.getTotal(), orderVOS);
    }

    /**
     * 用户取消订单
     * 1. 校验订单是否存在
     * 2. 校验订单已支付且处于可取消状态（待接单/已接单/派送中）
     * 3. 更新订单状态为已取消
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void cancel(Long id) {
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 校验：已支付且处于待接单/已接单/派送中才可取消
        Integer payStatus = orders.getPayStatus();
        Integer status = orders.getStatus();
        if (!Orders.PAID.equals(payStatus) ||
                !(Orders.TO_BE_CONFIRMED.equals(status)
                        || Orders.CONFIRMED.equals(status)
                        || Orders.DELIVERY_IN_PROGRESS.equals(status))) {
            throw new OrderBusinessException("当前订单状态不支持取消");
        }

        orders.setStatus(Orders.CANCELLED);
        orderMapper.update(orders);
    }

    /**
     * 完成订单
     * 1. 校验订单是否存在且已支付
     * 2. 校验订单状态为派送中
     * 3. 更新订单状态为已完成并设置结账时间
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void complete(Long id) {
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 校验订单已支付
        if (!Orders.PAID.equals(orders.getPayStatus())) {
            throw new OrderBusinessException("订单尚未支付，无法标记为完成");
        }
        // 校验只有派送中的订单才能完成
        if (!Orders.DELIVERY_IN_PROGRESS.equals(orders.getStatus())) {
            throw new OrderBusinessException("只有派送中的订单才能标记完成");
        }

        orders.setStatus(Orders.COMPLETED);
        orders.setCheckoutTime(LocalDateTime.now());
        orderMapper.update(orders);
    }

    /**
     * 接单
     * 1. 校验订单是否存在
     * 2. 校验订单状态为待接单
     * 3. 更新订单状态为已接单
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void confirm(Long id) {
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 校验只有待接单的订单才能接单
        if (!Orders.TO_BE_CONFIRMED.equals(orders.getStatus())) {
            throw new OrderBusinessException("只有待接单的订单才能接单");
        }

        orders.setStatus(Orders.CONFIRMED);
        orderMapper.update(orders);
    }

    /**
     * 拒单
     * 1. 校验订单是否存在
     * 2. 校验订单状态为待接单
     * 3. 更新订单状态为已取消并记录拒单原因
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void reject(Long id, String rejectReason) {
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 校验只有待接单的订单才能拒单
        if (!Orders.TO_BE_CONFIRMED.equals(orders.getStatus())) {
            throw new OrderBusinessException("只有待接单的订单才能拒单");
        }

        orders.setStatus(Orders.CANCELLED);
        orders.setRejectionReason(rejectReason);
        orderMapper.update(orders);
    }

    /**
     * 商家取消订单
     * 1. 校验订单是否存在
     * 2. 校验订单状态不是已完成/已取消
     * 3. 更新订单状态为已取消并记录取消原因
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void cancel(Long id, String cancelReason) {
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 已完成、已取消的订单不能再取消
        Integer status = orders.getStatus();
        if (Orders.COMPLETED.equals(status) || Orders.CANCELLED.equals(status)) {
            throw new OrderBusinessException("当前订单状态不支持取消");
        }

        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason(cancelReason);
        orderMapper.update(orders);
    }

    /**
     * 再来一单
     * 1. 根据订单ID查询所有订单明细
     * 2. 将订单明细转换为购物车对象
     * 3. 批量添加到当前用户的购物车中
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void repetition(Long id) {
        // 查询订单明细
        List<OrderDetail> orderDetailList = orderDetailMapper.selectByOrderId(id);
        if (orderDetailList == null || orderDetailList.isEmpty()) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 将每条订单明细转换为购物车对象并插入
        Long userId = BaseContext.getCurrentId();
        for (OrderDetail orderDetail : orderDetailList) {
            ShoppingCart shoppingCart = ShoppingCart.builder()
                    .userId(userId)
                    .dishId(orderDetail.getDishId())
                    .setmealId(orderDetail.getSetmealId())
                    .dishFlavor(orderDetail.getDishFlavor())
                    .name(orderDetail.getName())
                    .number(orderDetail.getNumber())
                    .amount(orderDetail.getAmount())
                    .image(orderDetail.getImage())
                    .createTime(LocalDateTime.now())
                    .build();
            shoppingCartMapper.insert(shoppingCart);
        }
    }

    /**
     * 派送订单
     * 1. 校验订单是否存在
     * 2. 校验订单状态为已接单（CONFIRMED）
     * 3. 更新订单状态为派送中（DELIVERY_IN_PROGRESS）
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delivery(Long id) {
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        // 校验只有已接单的订单才能派送
        if (!Orders.CONFIRMED.equals(orders.getStatus())) {
            throw new OrderBusinessException("只有已接单的订单才能派送");
        }
        // 更新订单状态为派送中
        orders.setStatus(Orders.DELIVERY_IN_PROGRESS);
        orderMapper.update(orders);
    }

    /**
     * 查询订单详情
     * 1. 根据ID查询订单
     * 2. 根据订单ID查询关联的订单明细
     * 3. 封装为OrderVO返回
     */
    @Override
    public OrderVO getDetail(Long id) {
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        List<OrderDetail> orderDetailList = orderDetailMapper.selectByOrderId(id);
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        return orderVO;
    }

    @Override
    public OrderStatisticsVO statistics() {
        Map map = new HashMap();
        map.put("status", Orders.TO_BE_CONFIRMED);
        Integer toBeConfirmed = orderMapper.countByMap(map);

        map.put("status", Orders.CONFIRMED);
        Integer confirmed = orderMapper.countByMap(map);

        map.put("status", Orders.DELIVERY_IN_PROGRESS);
        Integer deliveryInProgress = orderMapper.countByMap(map);

        return OrderStatisticsVO.builder()
                .toBeConfirmed(toBeConfirmed == null ? 0 : toBeConfirmed)
                .confirmed(confirmed == null ? 0 : confirmed)
                .deliveryInProgress(deliveryInProgress == null ? 0 : deliveryInProgress)
                .build();
    }
}