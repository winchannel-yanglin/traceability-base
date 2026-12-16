package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceProdMaterialOeVsRpTemplateExport {
    @ApiModelProperty(value = "SAP OE code")
    @ExcelProperty(value = "SAP OE code", index = 0)
    @ColumnWidth(value = 80)
    private String sapOeCode;
    @ApiModelProperty(value = "RP code")
    @ExcelProperty(value = "RP code", index = 1)
    @ColumnWidth(value = 80)
    private String rpCode;
}
