package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * QR与标签 导入模板DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QR与标签 导入DTO")
public class TraceLableQrcodeImportDto implements Serializable {

    @ApiModelProperty(value = "qr编码")
    @ExcelProperty(index = 0)
    private String qrCode;

    @ApiModelProperty(value = "标签编码")
    @ExcelProperty(index = 1)
    private String lableCode;

}
