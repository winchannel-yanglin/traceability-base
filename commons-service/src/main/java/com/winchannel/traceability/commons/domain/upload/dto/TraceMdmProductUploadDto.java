package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 物料 导入模板DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "物料 导入模板DTO")
public class TraceMdmProductUploadDto implements Serializable {

    @ApiModelProperty(value = "物料编码")
    @ExcelProperty(index = 0,value = "物料编码")
    private String prodCode;

    @ApiModelProperty(value = "物料名称")
    @ExcelProperty(index = 1,value = "物料名称")
    private String prodName;

    @ApiModelProperty(value = "花纹编码")
    @ExcelProperty(index = 2,value = "花纹编码")
    private String prodSeries;

}
