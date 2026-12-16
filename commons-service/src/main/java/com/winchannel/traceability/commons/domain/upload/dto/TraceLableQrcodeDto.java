package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;




@Data
public class TraceLableQrcodeDto {

    @ApiModelProperty(value = "序号")
    @ExcelProperty(index = 0)
    private Integer  number;

    @ApiModelProperty(value = "标签编码")
    @ExcelProperty(index = 1)
    private String  lableCode;

    @ApiModelProperty(value = "qr编码")
    @ExcelProperty(index = 2)
    private String qrCode;

    @ApiModelProperty(value = "描述")
    @ExcelProperty(index = 3)
    private String describe;

    @ApiModelProperty(value = "速度")
    @ExcelProperty(index = 4)
    private String speed;

    @ApiModelProperty(value = "花纹code")
    @ExcelProperty(index = 5)
    private String patternCode;
}
