package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: 你的名字
 * @Date: 2021/12/06/14:00
 * @Description:
 */
@Data
public class RetailOutboundTimeDto {
    @ApiModelProperty(value = "门店出库查询开始时间")
    private String start;
    @ApiModelProperty(value = "门店出库查询结束时间")
    private String end;
}
