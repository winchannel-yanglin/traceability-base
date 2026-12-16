package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: zwq
 * @Date: 2024/05/28/10:58
 * @Description: 售后退货订单查询入参
 */
@Data
public class AfterSaleReturnOrderDto extends BasePageRequest implements Serializable {

    @ApiModelProperty(value = "SKU编号")
    private String skuCode;
    @ApiModelProperty(value = "轮胎条形码")
    private String barCode;
    @ApiModelProperty(value = "轮胎二维码")
    private String qrCode;
    @ApiModelProperty(value = "RTM订单号")
    private String orderNo;
    @ApiModelProperty(value = "订单状态")
    private String orderStatus;

    @ApiModelProperty(value = "仓库扫码出库时间")
    private CdcOutboundTimeDto cdcOutboundTimeDto;
    @ApiModelProperty(value = "仓库扫码退回时间")
    private CdcScanReturnTimeDto cdcScanReturnTimeDto;

}
