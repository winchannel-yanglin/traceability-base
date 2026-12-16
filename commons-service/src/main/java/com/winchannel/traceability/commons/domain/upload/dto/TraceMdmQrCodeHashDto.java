package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceMdmQrCodeHashDto {
    @ApiModelProperty(value = "二维码")
    @ExcelProperty(index = 0)
    private String qrCode;
    @ApiModelProperty(value = "skuCode")
    @ExcelProperty(index = 1)
    private Integer skuCode;
}
