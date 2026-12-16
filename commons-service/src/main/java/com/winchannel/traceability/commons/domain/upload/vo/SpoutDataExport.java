package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpoutDataExport implements Serializable {

    @ApiModelProperty(value = "DOT")
    @ExcelProperty(value = "DOT", index = 0)
    @ColumnWidth(value = 30)
    private String productionWeek;
    @ApiModelProperty(value = "SKU编码")
    @ExcelProperty(value = "SKU编码", index = 1)
    @ColumnWidth(value = 30)
    private String skuCode;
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
    @ApiModelProperty(value = "sp 出库编码")
    @ExcelProperty(value = "sp 出库编码", index = 5)
    @ColumnWidth(value = 30)
    //private String sapCustno;
    private String createSp;
    @ApiModelProperty(value = "sp名称")
    @ExcelProperty(value = "sp名称", index = 6)
    @ColumnWidth(value = 30)
   // private String custName;
    private String createSpname;
    @ApiModelProperty(value = "sp转库发货地点")
    @ExcelProperty(value = "sp转库发货地点", index = 7)
    @ColumnWidth(value = 30)
    private String customerGpsFactoryName;
    @ApiModelProperty(value = "SP出库时间")
    @ExcelProperty(value = "SP出库时间", index = 8)
    @ColumnWidth(value = 30)
    private String timeStamp;

}
