package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author dingyanqing
 * @site 提供rtm接口信息的返回data对象
 * @company
 * @create 2022-08-16 19:46
 */
@Data
@Builder
@ToString
public class OrderStatusAndSecondOrderStatusVO implements Serializable {

    @ApiModelProperty(value = "订单状态")
    private String orderStatus;

    @ApiModelProperty(value = "二级订单状态")
    private String secondLevelOrderStatus;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    public OrderStatusAndSecondOrderStatusVO() {
    }

    public OrderStatusAndSecondOrderStatusVO(String orderStatus, String secondLevelOrderStatus, String orderNo) {
        this.orderStatus = orderStatus;
        this.secondLevelOrderStatus = secondLevelOrderStatus;
        this.orderNo = orderNo;
    }
}
