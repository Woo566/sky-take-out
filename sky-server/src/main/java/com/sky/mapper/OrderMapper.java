package com.sky.mapper;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    void insert(Orders orders);

    /**
     * 根据订单号查询订单
     */
    Orders getByNumber(String orderNumber);

    /**
     * 更新订单信息
     */
    void update(Orders orders);

    //分页查询订单历史
    List<Orders> historyOrders(OrdersPageQueryDTO ordersPageQueryDTO);

    //根据订单id查询订单
    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);

    //根据订单状态和下单时间查询订单
    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndOrdertimeLT(Integer status, LocalDateTime orderTime);

    //根据日期范围查询订单营业额
    double getTurnoverByDate(Map<String, Object> map);

    //根据日期范围查询订单数量
    Integer countOrders(Map<String, Object> map);

    //根据日期范围查询有效订单数量
    Integer countValidOrders(Map<String, Object> map);

    //根据日期范围查询Top10菜品
    List<Map<String, Object>> selectTop10(Map<String, Object> map);

}