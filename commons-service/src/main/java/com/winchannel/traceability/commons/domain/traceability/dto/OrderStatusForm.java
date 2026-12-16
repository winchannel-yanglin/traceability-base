package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author renlf
 * @Description
 * @Date 2022/5/30
 **/

@Data
public class OrderStatusForm {

    @ApiModelProperty(value = "订单号")
    private List<String> orderNo;

    @ApiModelProperty(value = "渠道：1:RTM  2: 中外运")
    private Integer channel;

    @ApiModelProperty(value = "类型：1: 中外运  2: 扫码枪")
    private Integer type;

    @ApiModelProperty(value = "订单状态")
    private String orderStatus;

    @ApiModelProperty(value = "二级订单状态")
    private String secondLevelOrderStatus;

    @ApiModelProperty(value = "发货时间")
    private String submitShipGoodsDate;
    @ApiModelProperty(value = "取消时间")
    private String cancelDate;

    @ApiModelProperty(value = "逐条取消类型:溯源的操作类型 1-整单退货/2-逐条退货/3-21天自动退货")
    private String refundTraceOptype;
}
