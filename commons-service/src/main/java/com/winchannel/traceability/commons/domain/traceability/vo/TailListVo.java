package com.winchannel.traceability.commons.domain.traceability.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author renlf
 * @Description
 * @Date 2022/5/24
 **/
@Data
public class TailListVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "transId")
    private Integer transId;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "订单出库时间")
    private String orderDeliveryTime;
    @ApiModelProperty(value = "出库方式 1 app端(默认) 2 pc端")
    private String orderIssueType;

    @ApiModelProperty(value = "SAP Material Number")
    private String skuCode;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "二维码")
    private String longQrCode;
    @ApiModelProperty(value = "条形码")
    private String beadBarcode;


    @ApiModelProperty(value = "条数")
    private String skuNum;
    @ApiModelProperty(value = "已扫码数量")
    private Integer scannedNum;
    @ApiModelProperty(value = "订单总轮胎数量")
    private String orderNum;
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
}
