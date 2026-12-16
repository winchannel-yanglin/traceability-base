package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 花纹 导入模板DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "花纹 导入模板DTO")
public class TraceMdmSeriesUploadDto implements Serializable {

    @ApiModelProperty(value = "花纹编码")
    @ExcelProperty(index = 0,value = "花纹编码")
    private String seriesCode;

    @ApiModelProperty(value = "花纹名称")
    @ExcelProperty(index = 1,value = "花纹名称")
    private String seriesName;

    @ApiModelProperty(value = "花纹URL")
    @ExcelProperty(index = 2,value = "花纹URL")
    private String seriesUrl;

}
