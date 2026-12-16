package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 二维码主数据 导入模板DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "二维码主数据 导入模板DTO")
public class TraceMdmQrCodeHashUploadDto implements Serializable {

    @ApiModelProperty(value = "版本")
    @ExcelProperty(index = 0,value = "版本")
    private String version;

    @ApiModelProperty(value = "销售国")
    @ExcelProperty(index = 1,value = "销售国")
    private String saleCountry;

    @ApiModelProperty(value = "二维码")
    @ExcelProperty(index = 2,value = "二维码")
    private String qrCode;

    @ApiModelProperty(value = "hash码")
    @ExcelProperty(index = 3,value = "hash码")
    private String hash;

}
