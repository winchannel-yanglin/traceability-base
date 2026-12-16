package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CollectionGpsExport {
    @ApiModelProperty(value = "sp/门店编码")
    @ExcelProperty(value = "sapCode", index = 0)
    @ColumnWidth(value = 30)
    private String custCode;

    @ApiModelProperty(value = "sp/门店名称")
    @ExcelProperty(value = "门店名称", index = 1)
    @ColumnWidth(value = 30)
    private String custName;

    @ApiModelProperty(value = "手机号")
    @ExcelProperty(value = "手机号", index = 2)
    @ColumnWidth(value = 30)
    private String mobile;

    @ApiModelProperty(value = "类型")
    @ExcelProperty(value = "类型", index = 3)
    @ColumnWidth(value = 30)
    private String type;


    @ApiModelProperty(value = "所属经销商")
    @ExcelProperty(value = "所属经销商", index = 4)
    @ColumnWidth(value = 30)
    private String parent;

    @ApiModelProperty(value = "抓取地址")
    @ExcelProperty(value = "抓取地址", index = 5)
    @ColumnWidth(value = 30)
    private String address;

    @ApiModelProperty(value = "经纬度")
    @ExcelProperty(value = "经纬度", index = 6)
    @ColumnWidth(value = 30)
    private String lonAndLat;
}
