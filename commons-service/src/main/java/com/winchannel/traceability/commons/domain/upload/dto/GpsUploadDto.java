package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GpsUploadDto {
    @ApiModelProperty(value = "sp/门店编码")
    @ExcelProperty(index = 0)
    private Integer sapCode;

    @ApiModelProperty(value = "sp/门店名称")
    @ExcelProperty(index = 1)
    private String custName;

    @ApiModelProperty(value = "仓库名称")
    @ExcelProperty(index = 2)
    private String factoryName;

    @ApiModelProperty(value = "经维度")
    @ExcelProperty(index = 3)
    private String gps;
}
