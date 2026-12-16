package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.traceability.model.RtmOrderMasterDataDetails;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SaveRtmOrderMasterDataDto {
    @ApiModelProperty(value = "发货单号")
    private String gyDoNumber;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "订单确认时间(揽收时间)")
    private String orderConfirmationTime;
    @ApiModelProperty(value = "rtm订单状态  " +
            "1 - 未确认\n" +
            "2 - 已取消\n" +
            "3 - 支付成功\n" +
            "4 - 支付失败\n" +
            "5 - 待支付\n" +
            "6 – 待收货\n" +
            "7 - 已收货/已完成（确认收货）\n" +
            "9 - 已送货\n" +
            "11 - 已关闭" )
    private String orderStatus;
    @ApiModelProperty(value = "二级订单状态  " +
            "已确认-10\n" +
            "已揽收-11\n" +
            "已发货-12\n" +
            "已送达-13\n" +
            "已送达-门店取货失败-17\n" +
            "已送达-仓库退回到门店物流已送达-18\n" +
            "已揽收-待取消-21\n" +
            "已发货-待取消-22\n" +
            "已送达-待取消-23\n" +
            "待取消-已送达-24\n" +
            "待取消-门店取货成功-14\n" +
            "待取消-仓库退货失败-15\n" +
            "待取消-仓库取货成功-16\n" +
            "确认收货-19\n" +
            "待取消后确认收货-20\n" +
            "门店取消成功-25\n" +
            "服务商确认后取消成功-26\n" +
            "服务商发货后取消成功-27\n" +
            "揽收后待取消成功-28 ")
    private String secondLevelOrderStatus;
    @ApiModelProperty(value = "订单sku数量")
    private String skuNum;
    @ApiModelProperty(value = "订单总轮胎数量")
    private String orderNum;
    @ApiModelProperty(value = "订单类型 1长尾;2京东;3-天猫2期；4-天猫养车")
    private String orderType;
    @ApiModelProperty(value = "服务商编码")
    private String spCode;
    @ApiModelProperty(value = "服务商名称")
    private String spName;
    @ApiModelProperty(value = "仓库编码")
    private String cdcCode;
    @ApiModelProperty(value = "门店编码")
    private String relCode;
    @ApiModelProperty(value = "门店名称")
    private String relName;
    @ApiModelProperty(value = "订单详情")
    private List<RtmOrderMasterDataDetails> rtmOrderMasterDataList;
    @ApiModelProperty(value = "1:代表外运仓，0：代表非外运发货仓")
    private Integer sinotransPlantFlag;
    @ApiModelProperty(value = "订单出库时间：天猫订单传入值")
    private String orderSubmitShipGoodsDate;


}
