package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceVo {
    private String id;
    @ApiModelProperty("产品名称")
    private String productName;
    @ApiModelProperty("门店名称")
    private String storeName;
    @ApiModelProperty("sku编码")
    private String prodCode;
    @ApiModelProperty("订单数量")
    private String quantity;
    @ApiModelProperty("当前数量")
    private String skuNum = "0";
    @ApiModelProperty(value = "顺序")
    private Integer order;
}
