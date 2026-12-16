package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CdcOutboundTimeDto {
    @ApiModelProperty(value = "仓库出库时间查询开始时间")
    private String start;
    @ApiModelProperty(value = "仓库出库时间查询结束时间")
    private String end;

    @ApiModelProperty(value = "仓库出库时间查询开始时间",hidden = true)
    private Long longStart;
    @ApiModelProperty(value = "仓库出库时间查询结束时间",hidden = true)
    private Long longEnd;
}
