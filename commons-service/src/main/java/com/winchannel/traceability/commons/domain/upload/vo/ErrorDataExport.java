package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ErrorDataExport {
    @ApiModelProperty(value = "唯一标识")
    @ExcelProperty(value = "唯一标识", index = 0)
    @ColumnWidth(value = 30)
    private String uniqueSign;
    @ApiModelProperty(value = "错误信息")
    @ExcelProperty(value = "错误信息", index = 1)
    @ColumnWidth(value = 80)
    private String errorMsg;

}
