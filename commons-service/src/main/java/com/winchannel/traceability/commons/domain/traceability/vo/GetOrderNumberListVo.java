package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class GetOrderNumberListVo {
    @ApiModelProperty(value = "订单id")
    private String orderId;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "订单创建时间")
    private Date submitDate;
    @ApiModelProperty(value = "零售商名称")
    private String retailerName;
    @ApiModelProperty("订单数量")
    private String quantity ="0";
    @ApiModelProperty("当前数量")
    private String skuNum = "0";
    @ApiModelProperty(value = "顺序")
    private Integer order;
    @ApiModelProperty(value = "打印标识  无记录 1  有记录 2")
    private String printType = "1";

    @ApiModelProperty("订单来源：TM：天猫；GY:固特异；")
    private String orderSource;

    @ApiModelProperty("订单服务商出库状态 1：已出库；2：未出库；")
    private String spOutboundStatus;

    @ApiModelProperty("DO单号")
    private String rtmDelivVbeln;
}
