package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: zwq
 * @Date: 2024/05/28/10:58
 * @Description: 仓库扫码退回时间
 */
@Data
public class CdcScanReturnTimeDto {
    @ApiModelProperty(value = "仓库扫码退回开始时间")
    private String start;
    @ApiModelProperty(value = "仓库扫码退回结束时间")
    private String end;
}
