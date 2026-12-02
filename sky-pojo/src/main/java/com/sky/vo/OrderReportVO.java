package com.sky.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("订单统计报表")
public class OrderReportVO implements Serializable {

    @ApiModelProperty("日期，以逗号分隔")
    private String dateList;

    @ApiModelProperty("每日订单数，以逗号分隔")
    private String orderCountList;

    @ApiModelProperty("每日有效订单数，以逗号分隔")
    private String validOrderCountList;

    @ApiModelProperty("订单总数")
    private Integer totalOrderCount;

    @ApiModelProperty("有效订单数")
    private Integer validOrderCount;

    @ApiModelProperty("订单完成率")
    private Double orderCompletionRate;

}