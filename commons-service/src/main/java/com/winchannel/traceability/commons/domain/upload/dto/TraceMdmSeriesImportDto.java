package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 花纹 导入DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "花纹 导入DTO")
public class TraceMdmSeriesImportDto implements Serializable {

    @ApiModelProperty(value = "花纹编码")
    @ExcelProperty(index = 0)
    private String seriesCode;

    @ApiModelProperty(value = "花纹名称")
    @ExcelProperty(index = 1)
    private String seriesName;

    @ApiModelProperty(value = "花纹URL")
    @ExcelProperty(index = 2)
    private String seriesUrl;

}
