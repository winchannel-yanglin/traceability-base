package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CdcSubmitTimeDto {
    @ApiModelProperty(value = "关联开始时间")
    private String start;
    @ApiModelProperty(value = "关联结束时间")
    private String end;
}
