package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class DataStatisticsDto extends BasePageRequest implements Serializable {
    @ApiModelProperty(value = "sap物料编码")
    private String sapMaterialNumber;
    @ApiModelProperty(value = "条形码")
    private String beadBarcode;
    @ApiModelProperty(value = "服务商名称")
    private String spName;
    @ApiModelProperty(value = "订单编号")
    private String orderNo;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "SAP发货单")
    private String gyDoNumber;
    @ApiModelProperty(value = "服务商入库查询时间")
    private SpInboundTimeDto spInboundTime;
    @ApiModelProperty(value = "服务商出库查询时间")
    private SpOutboundTimeDto spOutboundTime;
    @ApiModelProperty(value = "门店入库查询时间")
    private RetailInboundTimeDto retailInboundTime;
    @ApiModelProperty(value = "门店出库查询时间")
    private RetailOutboundTimeDto retailOutboundTime;
    @ApiModelProperty(value = "完成标志")
    private Integer completeFlag;
    @ApiModelProperty(value = "积分标识")
    private String integralFlag;
    @ApiModelProperty(value = "DOT")
    private String productionWeek;
    @ApiModelProperty(value = "门店入库 库名")
    private String rtlInFactoryName;

    @ApiModelProperty(value = "是否退回（1：是 0：否）")
    private String returnFlag;

    @ApiModelProperty(value = "订单类型 0 默认  1 长尾")
    private String orderType;

    @ApiModelProperty(value = "仓库出库时间")
    private CdcOutboundTimeDto cdcOutboundTimeDto;
    @ApiModelProperty(value = "CDC装箱清单")
    private String groupingQrCode;

    @ApiModelProperty(value = "订单渠道：1:RTM;2:JD")
    private Integer orderChannel;

}
