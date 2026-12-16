package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class TraceLablePatternExport {

    @ApiModelProperty(value = "花纹英文名称")
    @ExcelProperty(value = "花纹英文名称", index = 0)
    @ColumnWidth(value = 30)
    private String patternEnglishName;

    @ApiModelProperty(value = "花纹中文名称")
    @ExcelProperty(value = "花纹中文名称", index = 1)
    @ColumnWidth(value = 30)
    private String patternChineseName;

    @ApiModelProperty(value = "花纹描述")
    @ExcelProperty(value = "花纹描述", index = 2)
    @ColumnWidth(value = 30)
    private String patternDescribe;

    @ApiModelProperty(value = "特征")
    @ExcelProperty(value = "特征", index = 3)
    @ColumnWidth(value = 30)
    private String patternFasture;

    @ApiModelProperty(value = "SCT，excel字段")
    @ExcelProperty(value = "SCT", index = 4)
    @ColumnWidth(value = 30)
    private String patternSct;

    @ApiModelProperty(value = "产品标准号")
    @ExcelProperty(value = "产品标准号", index = 5)
    @ColumnWidth(value = 30)
    private String patternProdStandards;

    @ApiModelProperty(value = "尺寸")
    @ExcelProperty(value = "尺寸", index = 6)
    @ColumnWidth(value = 30)
    private String patternSize;

    @ApiModelProperty(value = "轮胎SAP编码")
    @ExcelProperty(value = "轮胎SAP编码", index = 7)
    @ColumnWidth(value = 30)
    private String tireSapCode;

    @ApiModelProperty(value = "产地")
    @ExcelProperty(value = "产地", index = 8)
    @ColumnWidth(value = 30)
    private String origin;

    @ApiModelProperty(value = "标签编码")
    @ExcelProperty(value = "标签编码", index = 9)
    @ColumnWidth(value = 30)
    private String lableCode;
}
