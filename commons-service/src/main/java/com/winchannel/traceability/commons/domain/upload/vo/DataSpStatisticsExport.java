package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DataSpStatisticsExport {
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
    @ApiModelProperty(value = "服务商编码")
    @ExcelProperty(value = "sp编码", index = 5)
    @ColumnWidth(value = 30)
    private String spCode;
    @ApiModelProperty(value = "服务商名称")
    @ExcelProperty(value = "sp名称", index = 6)
    @ColumnWidth(value = 30)
    private String spName;
    @ApiModelProperty(value = "服务商入库时间无时分秒")
    @ExcelProperty(value = "SP入库日期", index = 7)
    @ColumnWidth(value = 30)
    private String spInboundTimeDate;
    @ApiModelProperty(value = "服务商出库时间无时分秒")
    @ExcelProperty(value = "SP出库日期", index = 8)
    @ColumnWidth(value = 30)
    private String spOutboundTimeDate;
    @ApiModelProperty(value = "服务商入库时间")
    @ExcelProperty(value = "SP入库时间", index = 9)
    @ColumnWidth(value = 30)
    private String spInboundTime;
    @ApiModelProperty(value = "服务商出库时间")
    @ExcelProperty(value = "SP出库时间", index = 10)
    @ColumnWidth(value = 30)
    private String spOutboundTime;
    @ApiModelProperty(value = "SP出库仓库名称")
    @ExcelProperty(value = "SP出库仓库名称", index = 11)
    @ColumnWidth(value = 30)
    private String  customerGpsFactoryName;
    @ApiModelProperty(value = "RTM订单编号")
    @ExcelProperty(value = "RTM订单编号", index = 12)
    @ColumnWidth(value = 30)
    private String orderNo;
    @ApiModelProperty(value = "RTM确认时间")
    @ExcelProperty(value = "RTM确认时间", index = 13)
    @ColumnWidth(value = 30)
    private String orderConfirmationTime;
    @ApiModelProperty(value = "RTM发货时间")
    @ExcelProperty(value = "RTM发货时间", index = 14)
    @ColumnWidth(value = 30)
    private String orderShipmentTime;
    @ApiModelProperty(value = "RTM送达时间")
    @ExcelProperty(value = "RTM送达时间", index = 15)
    @ColumnWidth(value = 30)
    private String orderDeliveryTime;
    @ApiModelProperty(value = "入库门店名称")
    @ExcelProperty(value = "入库门店名称", index = 16)
    @ColumnWidth(value = 30)
    private String rtlInFactoryName;
    @ApiModelProperty(value = "售出门店名称")
    @ExcelProperty(value = "售出门店名称", index = 17)
    @ColumnWidth(value = 30)
    private String rtlOutFactoryName;
    @ApiModelProperty(value = "门店入库时间")
    @ExcelProperty(value = "门店入库时间", index = 18)
    @ColumnWidth(value = 30)
    private String retailInboundTime;
    @ApiModelProperty(value = "门店售出时间")
    @ExcelProperty(value = "门店售出时间", index = 19)
    @ColumnWidth(value = 30)
    private String retailOutboundTime;
    @ApiModelProperty(value = "退回次数")
    @ExcelProperty(value = "退回次数", index = 20)
    @ColumnWidth(value = 30)
    private Integer returnNum;

}
