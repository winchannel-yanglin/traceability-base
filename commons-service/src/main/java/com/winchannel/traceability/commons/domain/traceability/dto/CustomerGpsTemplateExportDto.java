package com.winchannel.traceability.commons.domain.traceability.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CustomerGpsTemplateExportDto {
    /*@ApiModelProperty(value = "sapCode")
    @ExcelProperty(value = "sapCode", index = 0)
    @ColumnWidth(value = 25)
    private String sapOeCode;

    @ApiModelProperty(value = "门店名称")
    @ExcelProperty(value = "门店名称", index = 1)
    @ColumnWidth(value =25)
    private String custName;

    @ApiModelProperty(value = "经纬度")
    @ExcelProperty(value = "经纬度", index = 2)
    @ColumnWidth(value = 25)
    private String location;

    @ApiModelProperty(value = "地址")
    @ExcelProperty(value = "地址", index = 3)
    @ColumnWidth(value = 30)
    private String factoryAddress;

    @ApiModelProperty(value = "所属经销商sapCode")
    @ExcelProperty(value = "地址", index = 4)
    @ColumnWidth(value = 25)
    private String parentCode;*/

    @ApiModelProperty(value = "门店编码")
    @ExcelProperty(index = 0,value = "门店编码")
    @ColumnWidth(value = 25)
    private String sapCode;

    @ApiModelProperty(value = "门店名称")
    @ExcelProperty(index = 1,value = "门店名称")
    @ColumnWidth(value = 25)
    private String custName;

    @ApiModelProperty(value = "经维度")
    @ExcelProperty(index = 2,value = "经维度")
    @ColumnWidth(value = 25)
    private String gps;

    @ApiModelProperty(value = "所属经销商sapCode")
    @ExcelProperty(index = 3,value = "所属经销商sapCode")
    @ColumnWidth(value = 25)
    private String parentCode;

    @ApiModelProperty(value = "门店类型")
    @ExcelProperty(index = 4,value = "门店类型")
    @ColumnWidth(value = 25)
    private String relType;


}
