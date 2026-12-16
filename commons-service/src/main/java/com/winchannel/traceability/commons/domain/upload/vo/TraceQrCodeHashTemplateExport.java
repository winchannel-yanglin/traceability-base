package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceQrCodeHashTemplateExport {
    @ApiModelProperty(value = "ISO-3 Country Code")
    @ExcelProperty(value = "ISO-3 Country Code", index = 0)
    @ColumnWidth(value = 50)
    private String country;
    @ApiModelProperty(value = "QR Code Version")
    @ExcelProperty(value = "QR Code Version", index = 1)
    @ColumnWidth(value = 20)
    private String version;
    @ApiModelProperty(value = "QR Code")
    @ExcelProperty(value = "QR Code", index = 2)
    @ColumnWidth(value = 60)
    private String qrCode;
    @ApiModelProperty(value = "Hash Code")
    @ExcelProperty(value = "Hash Code", index = 3)
    @ColumnWidth(value = 30)
    private String hashCode;

}
