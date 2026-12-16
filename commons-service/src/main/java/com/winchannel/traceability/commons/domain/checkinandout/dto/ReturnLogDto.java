package com.winchannel.traceability.commons.domain.checkinandout.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ReturnLogDto {
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "零售商名称")
    private String retailerName;
    @ApiModelProperty("订单数量")
    private String quantity ="0";
    @ApiModelProperty("产品名称")
    private String productName;
    @ApiModelProperty("sku编码")
    private String prodCode;
    @ApiModelProperty("调用渠道标识")
    private String orderType;
}
