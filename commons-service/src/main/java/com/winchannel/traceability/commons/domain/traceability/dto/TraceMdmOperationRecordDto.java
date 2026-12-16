package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceMdmOperationRecordDto {
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "零售商名称")
    private String retailerName;
    @ApiModelProperty(value = "订单总条数")
    private String quantity;
    @ApiModelProperty(value = "条码")
    private String beadBarcode;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "SKU编号")
    private String skuCode;
    @ApiModelProperty(value = "SKU描述")
    private String skuName;
    @ApiModelProperty(value = "是否成功 1 成功  2失败")
    private String successFlag;
    @ApiModelProperty(value = "失败原因")
    private String failDescribe;
}
