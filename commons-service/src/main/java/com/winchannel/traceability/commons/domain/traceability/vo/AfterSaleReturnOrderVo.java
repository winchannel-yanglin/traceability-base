package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: zwq
 * @Date: 2024/05/28/10:58
 * @Description: 售后退货订单Vo
 */

@ApiModel(value = "售后退货订单Vo")
@Data
public class AfterSaleReturnOrderVo implements Serializable {

    @ApiModelProperty(value = "SKU编号")
    private String skuCode;
    @ApiModelProperty(value = "轮胎条形码")
    private String barCode;
    @ApiModelProperty(value = "轮胎二维码")
    private String qrCode;
    @ApiModelProperty(value = "RTM订单编号")
    private String orderNo;
    @ApiModelProperty(value = "DO单号")
    private String gyDoNumber;
    @ApiModelProperty(value = "订单状态")
    private String orderStatus;
    @ApiModelProperty(value = "出库时间")
    private String outBondTime;
    @ApiModelProperty(value = "扫码退回时间")
    private String returnScanTime;

}

