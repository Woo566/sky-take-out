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
@ApiModel("订单状态统计")
public class OrderStatisticsVO implements Serializable {

    @ApiModelProperty("待接单数量")
    private Integer toBeConfirmed;

    @ApiModelProperty("待派送数量")
    private Integer confirmed;

    @ApiModelProperty("派送中数量")
    private Integer deliveryInProgress;
}