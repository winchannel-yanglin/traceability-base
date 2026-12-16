package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceSpTransferRecordExport {
    @ApiModelProperty(value = "发货时间")
    @ExcelProperty(value = "发货时间", index = 0)
    @ColumnWidth(value = 30)
    private String timeStamp;
    @ApiModelProperty(value = "发货仓库")
    @ExcelProperty(value = "发货仓库", index = 1)
    @ColumnWidth(value = 30)
    private String outRtmPlant;
    @ApiModelProperty(value = "发货服务商")
    @ExcelProperty(value = "发货服务商", index = 2)
    @ColumnWidth(value = 30)
    private String spOutCustName;
    @ApiModelProperty(value = "SAP发货单号")
    @ExcelProperty(value = "SAP发货单号", index = 3)
    @ColumnWidth(value = 30)
    private String gyDoNumber;
    @ApiModelProperty(value = "SKU编码")
    @ExcelProperty(value = "SKU编码", index = 4)
    @ColumnWidth(value = 30)
    private String skuCode;
    @ApiModelProperty(value = "轮胎描述")
    @ExcelProperty(value = "轮胎描述", index = 5)
    @ColumnWidth(value = 30)
    private String skuName;
    @ApiModelProperty(value = "SAP发货数量")
    @ExcelProperty(value = "SAP发货数量", index = 6)
    @ColumnWidth(value = 30)
    private String qrOutSkuNum;
    @ApiModelProperty(value = "扫码发货数量")
    @ExcelProperty(value = "扫码发货数量", index = 7)
    @ColumnWidth(value = 30)
    private String spOutSkuNum;
    @ApiModelProperty(value = "扫码完成标识")
    @ExcelProperty(value = "扫码完成标识", index = 8)
    @ColumnWidth(value = 30)
    private String scanCodeFlag;
    @ApiModelProperty(value = "收货时间")
    @ExcelProperty(value = "收货时间", index = 9)
    @ColumnWidth(value = 30)
    private String inTimeStamp;
    @ApiModelProperty(value = "收货仓库")
    @ExcelProperty(value = "收货仓库", index = 10)
    @ColumnWidth(value = 30)
    private String inRtmPlant;
    @ApiModelProperty(value = "收货服务商")
    @ExcelProperty(value = "收货服务商", index = 11)
    @ColumnWidth(value = 30)
    private String inCustName;
    @ApiModelProperty(value = "收货数量")
    @ExcelProperty(value = "收货数量", index = 12)
    @ColumnWidth(value = 30)
    private String spInSkuNum;
    @ApiModelProperty(value = "最新维护方式")
    @ExcelProperty(value = "最新维护方式", index = 13)
    @ColumnWidth(value = 30)
    private String updatedType;
}
