package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RetailInboundTimeDto {
    @ApiModelProperty(value = "门店入库查询开始时间")
    private String start;
    @ApiModelProperty(value = "门店入库查询结束时间")
    private String end;
}
