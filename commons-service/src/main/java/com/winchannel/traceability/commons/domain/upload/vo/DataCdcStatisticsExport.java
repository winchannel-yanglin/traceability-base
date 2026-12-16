package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DataCdcStatisticsExport {
    @ApiModelProperty(value = "发货工厂代码")
    @ExcelProperty(value = "发货工厂代码", index = 0)
    @ColumnWidth(value = 30)
    private String rtmPlant;
    @ApiModelProperty(value = "发货工厂名称")
    @ExcelProperty(value = "发货工厂名称", index = 1)
    @ColumnWidth(value = 30)
    private String custName;
    @ApiModelProperty(value = "条码")
    @ExcelProperty(value = "条码", index = 2)
    @ColumnWidth(value = 30)
    private String beadBarcode;
    @ApiModelProperty(value = "SAP单号")
    @ExcelProperty(value = "SAP单号", index = 3)
    @ColumnWidth(value = 30)
    private String gyDoNumber;
    @ApiModelProperty(value = "提交日期")
    @ExcelProperty(value = "提交日期", index = 4)
    @ColumnWidth(value = 30)
    private String cdcOutboundTime;
    @ApiModelProperty(value = "物料代码")
    @ExcelProperty(value = "物料代码", index = 5)
    @ColumnWidth(value = 30)
    private String sapMaterialNumber;
    @ApiModelProperty(value = "物料名称")
    @ExcelProperty(value = "物料名称", index = 6)
    @ColumnWidth(value = 30)
    private String prodName;
    @ApiModelProperty(value = "DOT")
    @ExcelProperty(value = "DOT", index = 7)
    @ColumnWidth(value = 30)
    private String productionWeek;
    @ApiModelProperty(value = "客户名称")
    @ExcelProperty(value = "客户名称", index = 8)
    @ColumnWidth(value = 30)
    private String spName;
    @ApiModelProperty(value = "SAP客户代码")
    @ExcelProperty(value = "SAP客户代码", index = 9)
    @ColumnWidth(value = 30)
    private String spCode;
    @ApiModelProperty(value = "二维码")
    @ExcelProperty(value = "二维码", index = 10)
    @ColumnWidth(value = 30)
    private String qrCode;
    @ApiModelProperty(value = "绑定人")
    @ExcelProperty(value = "绑定人", index = 11)
    @ColumnWidth(value = 30)
    private String name;
    @ApiModelProperty(value = "绑定时间")
    @ExcelProperty(value = "绑定时间", index = 12)
    @ColumnWidth(value = 30)
    private String bindingTime;
    @ApiModelProperty(value = "订单渠道：1RTM,2JD")
    @ExcelProperty(value = "订单渠道", index = 13)
    private String orderType;

}
