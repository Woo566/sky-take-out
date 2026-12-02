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
@ApiModel("销量Top10报表视图对象")
public class SalesTop10ReportVO implements Serializable {

    @ApiModelProperty("商品名称列表，以逗号分隔")
    private String nameList;

    @ApiModelProperty("销量列表，以逗号分隔")
    private String numberList;

}