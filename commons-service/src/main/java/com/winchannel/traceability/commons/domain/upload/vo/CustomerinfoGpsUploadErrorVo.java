package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerinfoGpsUploadErrorVo implements Serializable {
    @ApiModelProperty(value = "sp/门店编码")
    @ExcelProperty(index = 0)
    private String sapCode;

    @ApiModelProperty(value = "sp/门店名称")
    @ExcelProperty(index = 1)
    private String custName;

    @ApiModelProperty(value = "经维度")
    @ExcelProperty(index = 2)
    private String gps;

    @ApiModelProperty(value = "经销商sapCode")
    @ExcelProperty(index = 3)
    private String parentCode;

    @ApiModelProperty(value = "错误信息")
    @ExcelProperty(index = 4)
    private String errorMsg;

    @ApiModelProperty(value = "excel行")
    @ExcelProperty(index = 5)
    private String line;

}
