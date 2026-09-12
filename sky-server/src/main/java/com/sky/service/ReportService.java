package com.sky.service;

import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;

public interface ReportService {
    //根据日期范围查询营业额统计信息
    TurnoverReportVO turnoverStatistics(LocalDate beginDate, LocalDate endDate);

    //根据日期范围查询用户统计信息
    UserReportVO userStatistics(LocalDate beginDate, LocalDate endDate);

    //根据日期范围查询订单统计信息
    OrderReportVO ordersStatistics(LocalDate beginDate, LocalDate endDate);

    //根据日期范围查询销量排名top10
    SalesTop10ReportVO top10(LocalDate beginDate, LocalDate endDate);

    //导出运营数据报表
    void exportBusinessData(HttpServletResponse response);
}