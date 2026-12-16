package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "异常信息Vo")
public class UploadErrorVo implements Serializable {

    @ApiModelProperty(value = "错误信息")
    @ExcelProperty(index = 0)
    private String errorMsg;

    @ApiModelProperty(value = "excel行")
    @ExcelProperty(index = 1)
    private String line;

}
