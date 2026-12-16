package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class TraceLableQrcodeExport {

    @ApiModelProperty(value = "标签编码")
    @ExcelProperty(value = "标签编码", index = 0)
    @ColumnWidth(value = 30)
    private String  lableCode;

    @ApiModelProperty(value = "qr编码")
    @ExcelProperty(value = "qr编码", index = 1)
    @ColumnWidth(value = 30)
    private String qrCode;

    @ApiModelProperty(value = "描述")
    @ExcelProperty(value = "描述", index = 2)
    @ColumnWidth(value = 30)
    private String describe;

    @ApiModelProperty(value = "速度")
    @ExcelProperty(value = "速度", index = 3)
    @ColumnWidth(value = 30)
    private String speed;

    @ApiModelProperty(value = "花纹code")
    @ExcelProperty(value = "花纹code", index = 4)
    @ColumnWidth(value = 30)
    private String patternCode;
}
