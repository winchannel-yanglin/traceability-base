package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceMdmSeriesListPage extends PageInfo {
    @ApiModelProperty(value = "花纹Code")
    private String seriesCode;
    @ApiModelProperty(value = "花纹跳转地址")
    private String seriesUrl;
}
