package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceMdmProductListPageDto extends PageInfo {
    @ApiModelProperty(value = "物料编码")
    private String prodCode;
    @ApiModelProperty(value = "花纹")
    private String prodSeries;
}
