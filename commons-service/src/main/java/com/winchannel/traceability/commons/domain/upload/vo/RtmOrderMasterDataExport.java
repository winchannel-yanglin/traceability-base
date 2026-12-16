package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RtmOrderMasterDataExport {
    @ApiModelProperty(value = "发货单号")
    @ExcelProperty(value = "发货单号", index = 0)
    @ColumnWidth(value = 30)
    private String gyDoNumber;
    @ApiModelProperty(value = "订单号")
    @ExcelProperty(value = "订单号", index = 1)
    @ColumnWidth(value = 30)
    private String orderNo;
    @ApiModelProperty(value = "订单确认时间")
    @ExcelProperty(value = "订单确认时间", index = 2)
    @ColumnWidth(value = 30)
    private String orderConfirmationTime;
    @ApiModelProperty(value = "订单出库时间")
    @ExcelProperty(value = "订单出库时间", index = 3)
    @ColumnWidth(value = 30)
    private String orderDeliveryTime;
    @ApiModelProperty(value = "rtm订单状态")
    @ExcelProperty(value = "rtm订单状态", index = 4)
    @ColumnWidth(value = 30)
    private String orderStatus;
    @ApiModelProperty(value = "订单sku数量")
    @ExcelProperty(value = "订单sku数量", index = 5)
    @ColumnWidth(value = 30)
    private String skuNum;
    @ApiModelProperty(value = "订单总轮胎数量")
    @ExcelProperty(value = "订单总轮胎数量", index = 6)
    @ColumnWidth(value = 30)
    private String orderNum;
}
