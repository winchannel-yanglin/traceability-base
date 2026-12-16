package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class RtmOrderVO implements Serializable {

	@ApiModelProperty(value = "订单ID")
    private String orderId;

	@ApiModelProperty(value = "用户ID")
    private Long customerId;

	@ApiModelProperty(value = "订单日期")
    private Date orderDate;

	@ApiModelProperty(value = "订单号")
    private String orderNo;

	@ApiModelProperty(value = "订单状态")
    private String orderStatus;

	@ApiModelProperty(value = "订单来源：TM：天猫；GY:固特异；")
	private String orderSource;


}