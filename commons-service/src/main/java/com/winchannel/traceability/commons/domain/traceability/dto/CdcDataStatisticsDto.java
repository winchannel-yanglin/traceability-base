package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class CdcDataStatisticsDto extends BasePageRequest implements Serializable {
    @ApiModelProperty(value = "发货工厂代码")
    private String rtmPlant;
    @ApiModelProperty(value = "条形码")
    private String beadBarcode;
    @ApiModelProperty(value = "SAP发货单")
    private String gyDoNumber;
    @ApiModelProperty(value = "仓库提交时间")
    private CdcSubmitTimeDto cdcOutboundTime;
    @ApiModelProperty(value = "sap物料编码")
    private String sapMaterialNumber;
    @ApiModelProperty(value = "服务商编码")
    private String spCode;

    @ApiModelProperty(value = "订单渠道：1:RTM;2:JD")
    private Integer orderChannel;
}
