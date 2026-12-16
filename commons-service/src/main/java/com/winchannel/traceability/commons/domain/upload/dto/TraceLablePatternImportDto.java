package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 标签 导入DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "标签 导入DTO")
public class TraceLablePatternImportDto implements Serializable {

    @ApiModelProperty(value = "标签编码")
    @ExcelProperty(index = 0)
    private String lableCode;

    @ApiModelProperty(value = "轮胎SAP编码")
    @ExcelProperty(index = 1)
    private String tireSapCode;

}
