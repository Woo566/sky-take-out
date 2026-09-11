package com.sky.service.impl;

import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    //根据日期范围查询营业额统计信息
    @Override
    public TurnoverReportVO turnoverStatistics(LocalDate beginDate, LocalDate endDate) {
        //构造日期区间列表
        List<LocalDate> dateList = new ArrayList<>();
        List<Double> turnoverList = new ArrayList<>();

        dateList.add(beginDate);
        while (!beginDate.equals(endDate)) {
            beginDate = beginDate.plusDays(1);
            dateList.add(beginDate);
        }

        //遍历每一天查询营业额
        for (LocalDate date : dateList) {
            LocalDateTime begin = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);

            //构造查询参数map
            Map<String, Object> map = new HashMap<>();
            map.put("begin", begin);
            map.put("end", end);

            Double turnover = orderMapper.getTurnoverByDate(map);
            turnoverList.add(turnover == null ? 0.0 : turnover);
        }

        TurnoverReportVO turnoverReportVO = TurnoverReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .turnoverList(StringUtils.join(turnoverList, ","))
                .build();
        return turnoverReportVO;
    }

    //根据日期范围查询用户统计信息
    @Override
    public UserReportVO userStatistics(LocalDate beginDate, LocalDate endDate) {
        //构造日期区间列表
        List<LocalDate> dateList = new ArrayList<>();
        List<Integer> newUserList = new ArrayList<>();
        List<Integer> totalUserList = new ArrayList<>();

        dateList.add(beginDate);
        while (!beginDate.equals(endDate)) {
            beginDate = beginDate.plusDays(1);
            dateList.add(beginDate);
        }

        //遍历每一天查询新增用户数和累计用户数
        for (LocalDate date : dateList) {
            LocalDateTime begin = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);

            //构造查询参数map，查询当日新增用户
            Map<String, Object> map = new HashMap<>();
            map.put("begin", begin);
            map.put("end", end);

            Integer newUsers = userMapper.countNewUsers(map);
            newUserList.add(newUsers == null ? 0 : newUsers);

            //构造查询参数map，查询截至当日的累计用户
            Map<String, Object> totalMap = new HashMap<>();
            totalMap.put("end", end);

            Integer totalUsers = userMapper.countTotalUsers(totalMap);
            totalUserList.add(totalUsers == null ? 0 : totalUsers);
        }

        return UserReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .newUserList(StringUtils.join(newUserList, ","))
                .totalUserList(StringUtils.join(totalUserList, ","))
                .build();
    }

    //根据日期范围查询订单统计信息
    @Override
    public OrderReportVO ordersStatistics(LocalDate beginDate, LocalDate endDate) {
        //构造日期区间列表
        List<LocalDate> dateList = new ArrayList<>();
        List<Integer> orderCountList = new ArrayList<>();
        List<Integer> validOrderCountList = new ArrayList<>();

        dateList.add(beginDate);
        while (!beginDate.equals(endDate)) {
            beginDate = beginDate.plusDays(1);
            dateList.add(beginDate);
        }

        //遍历每一天查询订单数和有效订单数
        for (LocalDate date : dateList) {
            LocalDateTime begin = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);

            //构造查询参数map
            Map<String, Object> map = new HashMap<>();
            map.put("begin", begin);
            map.put("end", end);

            Integer orderCount = orderMapper.countOrders(map);
            orderCountList.add(orderCount == null ? 0 : orderCount);

            Integer validOrderCount = orderMapper.countValidOrders(map);
            validOrderCountList.add(validOrderCount == null ? 0 : validOrderCount);
        }

        //查询整个时间范围的订单总数和有效订单总数
        LocalDateTime begin = LocalDateTime.of(dateList.get(0), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(dateList.get(dateList.size() - 1), LocalTime.MAX);

        Map<String, Object> totalMap = new HashMap<>();
        totalMap.put("begin", begin);
        totalMap.put("end", end);

        Integer totalOrderCount = orderMapper.countOrders(totalMap);
        Integer validOrderCount = orderMapper.countValidOrders(totalMap);

        totalOrderCount = totalOrderCount == null ? 0 : totalOrderCount;
        validOrderCount = validOrderCount == null ? 0 : validOrderCount;

        //计算订单完成率
        Double orderCompletionRate = totalOrderCount == 0 ? 0.0 : validOrderCount * 1.0 / totalOrderCount;

        return OrderReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .orderCountList(StringUtils.join(orderCountList, ","))
                .validOrderCountList(StringUtils.join(validOrderCountList, ","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    //根据日期范围查询销量排名top10
    @Override
    public SalesTop10ReportVO top10(LocalDate beginDate, LocalDate endDate) {
        LocalDateTime begin = LocalDateTime.of(beginDate, LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(endDate, LocalTime.MAX);

        //构造查询参数map
        Map<String, Object> map = new HashMap<>();
        map.put("begin", begin);
        map.put("end", end);

        //查询销量排名top10的商品
        List<Map<String, Object>> top10List = orderMapper.selectTop10(map);

        List<String> nameList = new ArrayList<>();
        List<Integer> numberList = new ArrayList<>();

        //遍历查询结果，分别提取商品名称和销量
        for (Map<String, Object> row : top10List) {
            nameList.add((String) row.get("name"));
            numberList.add(((Number) row.get("number")).intValue());
        }

        return SalesTop10ReportVO.builder()
                .nameList(StringUtils.join(nameList, ","))
                .numberList(StringUtils.join(numberList, ","))
                .build();
    }
}