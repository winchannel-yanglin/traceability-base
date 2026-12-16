package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 二维码主数据 导入DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "二维码主数据 导入DTO")
public class TraceMdmQrCodeHashImportDto implements Serializable {

    @ApiModelProperty(value = "版本")
    @ExcelProperty(index = 0)
    private String version;

    @ApiModelProperty(value = "销售国")
    @ExcelProperty(index = 1)
    private String saleCountry;

    @ApiModelProperty(value = "二维码")
    @ExcelProperty(index = 2)
    private String qrCode;

    @ApiModelProperty(value = "hash码")
    @ExcelProperty(index = 3)
    private String hash;

}
