package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 条形码主数据 导入模板DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "条形码主数据 导入模板DTO")
public class TraceProdMaterialUploadDto implements Serializable {

    @ApiModelProperty(value = "条码编码")
    @ExcelProperty(index = 0,value = "条码编码")
    private String tireSerialNo;

    @ApiModelProperty(value = "物料编码")
    @ExcelProperty(index = 1,value = "物料编码")
    private String materialNo;

    @ApiModelProperty(value = "出厂时间")
    @ExcelProperty(index = 2,value = "出厂时间")
    private String productionWeek;

}
