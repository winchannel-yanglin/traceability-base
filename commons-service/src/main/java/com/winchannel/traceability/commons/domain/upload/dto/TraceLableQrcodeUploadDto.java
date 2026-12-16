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
@ApiModel(value = "QR与标签 导入模板DTO")
public class TraceLableQrcodeUploadDto implements Serializable {

    @ApiModelProperty(value = "qr编码")
    @ExcelProperty(index = 0,value = "qr编码")
    private String qrCode;

    @ApiModelProperty(value = "标签编码")
    @ExcelProperty(index = 1,value = "标签编码")
    private String lableCode;

}
