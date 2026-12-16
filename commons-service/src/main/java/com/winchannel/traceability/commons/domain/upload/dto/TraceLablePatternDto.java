package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;



@Data
public class TraceLablePatternDto {

    @ApiModelProperty(value = "花纹英文名称")
    @ExcelProperty(index = 0)
    private String patternEnglishName;

    @ApiModelProperty(value = "花纹中文名称")
    @ExcelProperty(index = 1)
    private String patternChineseName;

    @ApiModelProperty(value = "花纹描述")
    @ExcelProperty(index = 2)
    private String patternDescribe;

    @ApiModelProperty(value = "特征")
    @ExcelProperty(index = 3)
    private String patternFasture;

    @ApiModelProperty(value = "SCT，excel字段")
    @ExcelProperty(index = 4)
    private String patternSct;

    @ApiModelProperty(value = "产品标准号")
    @ExcelProperty(index = 5)
    private String patternProdStandards;

    @ApiModelProperty(value = "尺寸")
    @ExcelProperty(index = 6)
    private String patternSize;

    @ApiModelProperty(value = "轮胎SAP编码")
    @ExcelProperty(index = 7)
    private String tireSapCode;

    @ApiModelProperty(value = "产地")
    @ExcelProperty(index = 8)
    private String origin;

    @ApiModelProperty(value = "标签编码")
    @ExcelProperty(index = 9)
    private String lableCode;
}
