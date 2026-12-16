package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceMdmOperationRecordsExport {
    @ApiModelProperty(value = "订单号")
    @ExcelProperty(value = "订单号", index = 0)
    @ColumnWidth(value = 30)
    private String orderNo;
    @ApiModelProperty(value = "零售商名称")
    @ExcelProperty(value = "零售商名称", index = 1)
    @ColumnWidth(value = 30)
    private String retailerName;
    @ApiModelProperty(value = "订单总条数")
    @ExcelProperty(value = "订单总条数", index = 2)
    @ColumnWidth(value = 30)
    private String quantity;
    @ApiModelProperty(value = "sku编码")
    @ExcelProperty(value = "sku编码", index = 3)
    @ColumnWidth(value = 30)
    private String skuCode;
    @ApiModelProperty(value = "sku数量")
    @ExcelProperty(value = "sku数量", index = 4)
    @ColumnWidth(value = 30)
    private String skuNum;
    @ApiModelProperty(value = "失败次数")
    @ExcelProperty(value = "失败次数", index = 5)
    @ColumnWidth(value = 30)
    private String failNum;
    @ApiModelProperty(value = "成功次数")
    @ExcelProperty(value = "成功次数", index = 6)
    @ColumnWidth(value = 30)
    private String successNum;

}
