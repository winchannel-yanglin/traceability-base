package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LongTailDataStatisticsExport {

    @ApiModelProperty(value = "DOT")
    @ExcelProperty(value = "DOT", index = 0)
    @ColumnWidth(value = 30)
    private String productionWeek;
    @ApiModelProperty(value = "sap物料编码")
    @ExcelProperty(value = "SKU编码", index = 1)
    @ColumnWidth(value = 30)
    private String sapMaterialNumber;
    @ApiModelProperty(value = "SAP发货单")
    @ExcelProperty(value = "SAP发货单", index = 2)
    @ColumnWidth(value = 30)
    private String gyDoNumber;
    @ApiModelProperty(value = "条形码")
    @ExcelProperty(value = "条形码", index = 3)
    @ColumnWidth(value = 30)
    private String beadBarcode;
    @ApiModelProperty(value = "二维码")
    @ExcelProperty(value = "二维码", index = 4)
    @ColumnWidth(value = 30)
    private String qrCode;
    @ApiModelProperty(value = "仓库代码")
    @ExcelProperty(value = "仓库代码", index = 5)
    @ColumnWidth(value = 30)
    private String rtmPlant;
    @ApiModelProperty(value = "仓库名称")
    @ExcelProperty(value = "仓库名称", index = 6)
    @ColumnWidth(value = 30)
    private String cdcOutFactoryName;
    @ApiModelProperty(value = "仓库出库时间")
    @ExcelProperty(value = "仓库出库时间", index = 7)
    @ColumnWidth(value = 30)
    private String cdcOutboundTime;
    @ApiModelProperty(value = "服务商名称")
    @ExcelProperty(value = "服务商名称", index = 8)
    @ColumnWidth(value = 30)
    //private String spInFactoryName;
    private String spName;
    @ApiModelProperty(value = "RTM订单编号")
    @ExcelProperty(value = "RTM订单编号", index = 9)
    @ColumnWidth(value = 30)
    private String orderNo;
    @ApiModelProperty(value = "RTM确认时间")
    @ExcelProperty(value = "RTM确认时间", index = 10)
    @ColumnWidth(value = 30)
    private String orderConfirmationTime;
    @ApiModelProperty(value = "RTM发货时间")
    @ExcelProperty(value = "RTM发货时间", index = 11)
    @ColumnWidth(value = 30)
    private String orderShipmentTime;
    @ApiModelProperty(value = "RTM送达时间")
    @ExcelProperty(value = "RTM送达时间", index = 12)
    @ColumnWidth(value = 30)
    private String orderDeliveryTime;
    @ApiModelProperty(value = "入库门店类型")
    @ExcelProperty(value = "入库门店类型", index = 13)
    @ColumnWidth(value = 30)
    private String relInRelType;
    @ApiModelProperty(value = "入库门店名称")
    @ExcelProperty(value = "入库门店名称", index = 14)
    @ColumnWidth(value = 30)
    private String rtlInFactoryName;
    @ApiModelProperty(value = "门店入库时间")
    @ExcelProperty(value = "门店入库时间", index = 15)
    @ColumnWidth(value = 30)
    private String retailInboundTime;
    @ApiModelProperty(value = "售出门店类型")
    @ExcelProperty(value = "售出门店类型", index = 16)
    @ColumnWidth(value = 30)
    private String relOutRelType;
    @ApiModelProperty(value = "售出门店名称")
    @ExcelProperty(value = "售出门店名称", index = 17)
    @ColumnWidth(value = 30)
    private String rtlOutFactoryName;
    @ApiModelProperty(value = "门店商出库时间")
    @ExcelProperty(value = "门店售出时间", index = 18)
    @ColumnWidth(value = 30)
    private String retailOutboundTime;
    @ApiModelProperty(value = "完成标识")
    @ExcelProperty(value = "完成标识", index = 19)
    @ColumnWidth(value = 30)
    private String completeFlag;
   /* @ApiModelProperty(value = "退回次数")
    @ExcelProperty(value = "退回次数", index = 20)
    @ColumnWidth(value = 30)
    private Integer returnNum;*/
   /* @ApiModelProperty(value = "轮胎流转详情")
    @ExcelProperty(value = "轮胎流转详情", index = 21)
    @ColumnWidth(value = 60)
    private String browsHis;*/

    @ApiModelProperty(value = "订单渠道：1RTM,2JD")
    @ExcelProperty(value = "订单渠道", index = 20)
    private String orderType;
}
