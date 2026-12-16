package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 售后订单退货统计导出
 */
@Data
public class AfterSaleReturnOrderExport {

    @ApiModelProperty(value = "SKU编号")
    @ExcelProperty(value = "SKU编号", index = 0)
    @ColumnWidth(value = 30)
    private String skuCode;
    @ApiModelProperty(value = "轮胎条码")
    @ExcelProperty(value = "轮胎条码", index = 1)
    @ColumnWidth(value = 30)
    private String barCode;
    @ApiModelProperty(value = "轮胎二维码")
    @ExcelProperty(value = "轮胎二维码", index = 2)
    @ColumnWidth(value = 30)
    private String qrCode;
    @ApiModelProperty(value = "RTM订单编号")
    @ExcelProperty(value = "RTM订单编号", index = 3)
    @ColumnWidth(value = 30)
    private String orderNo;
    @ApiModelProperty(value = "订单状态")
    @ExcelProperty(value = "订单状态", index = 4)
    @ColumnWidth(value = 30)
    private String orderStatus;
    @ApiModelProperty(value = "出库时间")
    @ExcelProperty(value = "出库时间", index = 5)
    @ColumnWidth(value = 30)
    private String outBondTime;
    @ApiModelProperty(value = "扫码退回时间")
    @ExcelProperty(value = "扫码退回时间", index = 6)
    @ColumnWidth(value = 30)
    private String returnScanTime;
}
