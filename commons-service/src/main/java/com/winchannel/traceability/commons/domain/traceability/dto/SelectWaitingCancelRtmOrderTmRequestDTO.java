package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

/**
 *@description天猫订单待取消列表请求参数
 *@author dyq
 *@date  2022/10/24
 */
@Data
@ToString
public class SelectWaitingCancelRtmOrderTmRequestDTO extends PageInfo {
    @ApiModelProperty(value = "发货单号")
    private String gyDoNumber;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "rtm订单状态 " +
            "已发货-待取消”【22】\n" +
            "已送达-待取消”【23】\n" +
            "待取消-已送达”【24】\n" +
            "待取消-门店取货成功”【14】\n" +
            "待取消-仓库退货失败”【15】\n" +
            "待取消-仓库取货成功”【16】\n" +
            "7 - 已收货\n" +
            "9 - 已送货\n" +
            "11 - 已关闭")
    private String orderStatus;

    @ApiModelProperty(value = "出库开始时间")
    private String orderDeliveryTimeStart;

    @ApiModelProperty(value = "出库结束时间")
    private String orderDeliveryTimeEnd;

}
