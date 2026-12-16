package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CdcDataStatisticsVo {
    @ApiModelProperty(value = "发货工厂代码")
    private String rtmPlant;
    @ApiModelProperty(value = "发货工厂名称")
    private String custName;
    @ApiModelProperty(value = "条形码")
    private String beadBarcode;
    @ApiModelProperty(value = "SAP发货单")
    private String gyDoNumber;
    @ApiModelProperty(value = "仓库出库时间")
    private String cdcOutboundTime;
    @ApiModelProperty(value = "sap物料编码")
    private String sapMaterialNumber;
    @ApiModelProperty(value = "物料名称")
    private String prodName;
    @ApiModelProperty(value = "DOT")
    private String productionWeek;
    @ApiModelProperty(value = "服务商名称")
    private String spName;
    @ApiModelProperty(value = "服务商编码")
    private String spCode;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "绑定人")
    private String name;
    @ApiModelProperty(value = "绑定时间")
    private String bindingTime;

    @ApiModelProperty(value = "订单渠道")
    private String orderType;
}
