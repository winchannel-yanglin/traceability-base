package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class DataStatisticsVo  implements Serializable {
    @ApiModelProperty(value = "sap物料编码")
    private String sapMaterialNumber;
    @ApiModelProperty(value = "SAP发货单")
    private String gyDoNumber;
    @ApiModelProperty(value = "条形码")
    private String beadBarcode;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
//    @ApiModelProperty(value = "二维码长链接")
//    private String longQrCode;
    @ApiModelProperty(value = "CDC装箱清单")
    private String groupingQrCode;
    @ApiModelProperty(value = "cdc出库 库名")
    private String cdcOutFactoryName;
    @ApiModelProperty(value = "cdc出库 Lat坐标")
    private String cdcOutGpsLat;
    @ApiModelProperty(value = "cdc出库 Lon坐标")
    private String cdcOutGpsLon;
    @ApiModelProperty(value = "sp 入库编码")
    private String spInFactoryNo;
    @ApiModelProperty(value = "sp出库 库名")
    private String spInFactoryName;
    @ApiModelProperty(value = "sp出库 Lat坐标")
    private String spInGpsLat;
    @ApiModelProperty(value = "sp入库 Lon坐标")
    private String spInGpsLon;
    @ApiModelProperty(value = "sp 出库编码")
    private String spOutFactoryNo;
    @ApiModelProperty(value = "sp出库 库名")
    private String spOutFactoryName;
    @ApiModelProperty(value = "sp出库 Lat坐标")
    private String spOutGpsLat;
    @ApiModelProperty(value = "sp出库 Lon坐标")
    private String spOutGpsLon;
    @ApiModelProperty(value = "服务商编码")
    private String spCode;
    @ApiModelProperty(value = "服务商名称")
    private String spName;
    @ApiModelProperty(value = "服务商入库时间")
    private String spInboundTime;
    @ApiModelProperty(value = "服务商出库时间")
    private String spOutboundTime;
    @ApiModelProperty(value = "订单编号")
    private String orderNo;
    @ApiModelProperty(value = "RTM确认时间")
    private String orderConfirmationTime;
    @ApiModelProperty(value = "RTM发货时间")
    private String orderShipmentTime;
    @ApiModelProperty(value = "RTM送达时间")
    private String orderDeliveryTime;
    @ApiModelProperty(value = "门店入库 库名")
    private String rtlInFactoryName;
    @ApiModelProperty(value = "门店出库 Lat坐标")
    private String rtlInGpsLat;
    @ApiModelProperty(value = "门店入库 Lon坐标")
    private String rtlInGpsLon;
    @ApiModelProperty(value = "门店出库 库名")
    private String rtlOutFactoryName;
    @ApiModelProperty(value = "门店出库 Lat坐标")
    private String rtlOutGpsLat;
    @ApiModelProperty(value = "门店出库 Lon坐标")
    private String rtlOutGpsLon;
    @ApiModelProperty(value = "名称")
    private String custName;
    @ApiModelProperty(value = "门店入库时间")
    private String retailInboundTime;
    @ApiModelProperty(value = "门店商出库时间")
    private String retailOutboundTime;
    @ApiModelProperty(value = "完成标志")
    private String completeFlag;
    @ApiModelProperty(value = "积分标识 默认1无 2有")
    private String integralFlag;
    @ApiModelProperty(value = "DOT")
    private String productionWeek;
    @ApiModelProperty(value = "REL 类型 入库门店类型")
    private String relInRelType;
    @ApiModelProperty(value = "REL 类型 出库门店类型")
    private String relOutRelType;
    @ApiModelProperty(value = "仓库串货标识")
    private String collusionFlag;
    @ApiModelProperty(value = "服务商串货标识")
    private String relCollusionFlag;
    @ApiModelProperty(value = "退回次数")
    private Integer returnNum;
    @ApiModelProperty(value = "发货工厂代码")
    private String rtmPlant;
    @ApiModelProperty(value = "cdc出库时间")
    private String cdcOutboundTime;
    @ApiModelProperty(value = "二维码来源：cdc_rdc_link：（外运）；warehouse_link：长尾仓库")
    private String source;
    @ApiModelProperty(value = "服务商仓库名称")
    private String customerGpsFactoryName;
    @ApiModelProperty(value = "逐条取消类型:溯源的操作类型 1-整单退货/2-逐条退货/3-21天自动退货")
    private String refundTraceOptype;
    @ApiModelProperty(value = "订单渠道")
    private String orderType;

}

