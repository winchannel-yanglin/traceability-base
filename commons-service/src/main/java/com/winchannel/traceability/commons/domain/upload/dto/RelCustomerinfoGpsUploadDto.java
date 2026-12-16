package com.winchannel.traceability.commons.domain.upload.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RelCustomerinfoGpsUploadDto implements Serializable {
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

    @ApiModelProperty(value = "门店类型")
    @ExcelProperty(index = 4,value = "门店类型")
    private String relType;
}
