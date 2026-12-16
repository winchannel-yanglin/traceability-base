package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 条形码主数据 导入DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "条形码主数据 导入DTO")
public class TraceProdMaterialImportDto implements Serializable {

    @ApiModelProperty(value = "条码编码")
    @ExcelProperty(index = 0)
    private String tireSerialNo;

    @ApiModelProperty(value = "物料编码")
    @ExcelProperty(index = 1)
    private String materialNo;

    @ApiModelProperty(value = "出厂时间")
    @ExcelProperty(index = 2)
    private String productionWeek;

}
