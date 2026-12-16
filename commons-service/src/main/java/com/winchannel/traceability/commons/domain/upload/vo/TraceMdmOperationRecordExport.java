package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceMdmOperationRecordExport {

    @ApiModelProperty(value = "RTM订单号")
    @ExcelProperty(value = "RTM订单号", index = 0)
    @ColumnWidth(value = 30)
    private String orderNo;
    @ApiModelProperty(value = "零售商")
    @ExcelProperty(value = "零售商", index = 1)
    @ColumnWidth(value = 30)
    private String retailerName;
    @ApiModelProperty(value = "订单总条数")
    @ExcelProperty(value = "订单总条数", index = 2)
    @ColumnWidth(value = 30)
    private String quantity;
    @ApiModelProperty(value = "条码")
    @ExcelProperty(value = "条码", index = 3)
    @ColumnWidth(value = 30)
    private String beadBarcode;
    @ApiModelProperty(value = "二维码")
    @ExcelProperty(value = "二维码", index = 4)
    @ColumnWidth(value = 30)
    private String qrCode;
    @ApiModelProperty(value = "SKU编号")
    @ExcelProperty(value = "SKU编号", index = 5)
    @ColumnWidth(value = 30)
    private String skuCode;
    @ApiModelProperty(value = "SKU描述")
    @ExcelProperty(value = "SKU描述", index = 6)
    @ColumnWidth(value = 30)
    private String skuName;
    @ApiModelProperty(value = "是否成功")
    @ExcelProperty(value = "是否成功", index = 7)
    @ColumnWidth(value = 30)
    private String successFlag;
    @ApiModelProperty(value = "失败原因")
    @ExcelProperty(value = "失败原因", index = 8)
    @ColumnWidth(value = 30)
    private String failDescribe;
}
