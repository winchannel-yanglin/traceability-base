package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * OE和RP关系 导入模板DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "OE和RP关系 导入模板DTO")
public class TraceProdMaterialOevsrpUploadDto implements Serializable {

    @ApiModelProperty(value = "SAP OE code")
    @ExcelProperty(index = 0,value = "SAP OE code")
    private String sapOeCode;

    @ApiModelProperty(value = "RP code")
    @ExcelProperty(index = 1,value = "RP code")
    private String rpCode;

}
