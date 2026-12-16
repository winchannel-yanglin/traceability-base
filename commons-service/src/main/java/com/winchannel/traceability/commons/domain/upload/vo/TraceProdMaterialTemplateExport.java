package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceProdMaterialTemplateExport {
    @ApiModelProperty(value = "条码编码")
    @ExcelProperty(value = "条码编码", index = 0)
    @ColumnWidth(value = 50)
    private String tireSerialNo;
    @ApiModelProperty(value = "物料编码")
    @ExcelProperty(value = "物料编码", index = 1)
    @ColumnWidth(value = 50)
    private String materialNo;

    @ApiModelProperty(value = "出厂时间")
    @ExcelProperty(value = "出厂时间", index = 2)
    @ColumnWidth(value = 50)
    private String productionWeek;

}
