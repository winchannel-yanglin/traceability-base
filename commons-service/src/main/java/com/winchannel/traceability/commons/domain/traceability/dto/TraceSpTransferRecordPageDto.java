package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceSpTransferRecordPageDto extends PageInfo {
    @ApiModelProperty(value = "发货时间")
    private String timeStamp;
    @ApiModelProperty(value = "发货仓库")
    private String outRtmPlant;
    @ApiModelProperty(value = "发货服务商")
    private String spOutCustName;
    @ApiModelProperty(value = "SAP发货单号")
    private String gyDoNumber;
    @ApiModelProperty(value = "SKU编码")
    private String skuCode;
    @ApiModelProperty(value = "轮胎描述")
    private String skuName;
    @ApiModelProperty(value = "扫码完成标识")
    private String scanCodeFlag;
    @ApiModelProperty(value = "收货时间")
    private String inTimeStamp;
    @ApiModelProperty(value = "收货仓库")
    private String inRtmPlant;
    @ApiModelProperty(value = "收货服务商")
    private String inCustName;
    @ApiModelProperty(value = "最新维护时间")
    private String maintenanceTime;
    @ApiModelProperty(value = "最新维护方式")
    private String updatedType;
}
