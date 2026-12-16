package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GpsUploadExport {

    @ApiModelProperty(value = "sp/门店编码")
    @ExcelProperty(value = "sapCode", index = 0)
    @ColumnWidth(value = 30)
    private String custCode;

    @ApiModelProperty(value = "sp/门店名称")
    @ExcelProperty(value = "门店名称", index = 1)
    @ColumnWidth(value = 30)
    private String custName;

    @ApiModelProperty(value = "仓库名称")
    @ExcelProperty(value = "仓库名称", index = 2)
    @ColumnWidth(value = 30)
    private String factoryName;

    @ApiModelProperty(value = "经纬度")
    @ExcelProperty(value = "经纬度", index = 3)
    @ColumnWidth(value = 30)
    private String gps;
}
