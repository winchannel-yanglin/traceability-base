package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/6/916:34
 */
@Data
public class ScanDataDto {

    @ApiModelProperty(value = "用户编码")
    private String custCode;

    @ApiModelProperty(value = "订单编码")
    private String orderNo;

    @ApiModelProperty(value = "出入标识:in/out")
    private String transType;
}
