package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TraceTransReturnGoodsDetailVo implements Serializable {
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "skuCode")
    private String skuCode;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "条形码")
    private String beadBarcode;
    @ApiModelProperty("订单来源：TM：天猫；GY:固特异；")
    private String orderSource;
    @ApiModelProperty("条码出入标识")
    private String orderTransType;

}
