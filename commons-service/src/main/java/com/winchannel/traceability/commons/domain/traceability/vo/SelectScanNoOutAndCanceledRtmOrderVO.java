package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("已扫码未出库且已取消订单")
public class SelectScanNoOutAndCanceledRtmOrderVO {

    @ApiModelProperty("天猫订单号")
    private String tmOrderNo;

    @ApiModelProperty("sap订单号")
    private String sapOrderNo;
    @ApiModelProperty("物料代码SAP code")
    private String materialSapCode;
    @ApiModelProperty("轮胎子口码")
    private String tireTreadCode;
    @ApiModelProperty("标签二维码")
    private String qrCode;
    @ApiModelProperty("发货仓库")
    private String deliveryWarehouse;
    @ApiModelProperty("Storage location")
    private String storageLocation;
}
