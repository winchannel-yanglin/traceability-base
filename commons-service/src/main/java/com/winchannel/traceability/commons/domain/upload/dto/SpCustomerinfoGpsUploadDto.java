package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpCustomerinfoGpsUploadDto implements Serializable {
    @ApiModelProperty(value = "sp/门店编码")
    @ExcelProperty(index = 0,value = "门店编码")
    private String sapCode;

    @ApiModelProperty(value = "sp/门店名称")
    @ExcelProperty(index = 1,value = "服务商名称")
    private String custName;

    @ApiModelProperty(value = "仓库名称")
    @ExcelProperty(index = 2,value = "仓库名称")
    private String factoryName;

    @ApiModelProperty(value = "仓库地址")
    @ExcelProperty(index = 3,value = "仓库地址")
    private String factoryAddress;

    @ApiModelProperty(value = "经维度")
    @ExcelProperty(index = 4,value = "经维度")
    private String gps;
}
