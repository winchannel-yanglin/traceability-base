package com.winchannel.traceability.commons.domain.login.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PositioningTimelinessDto {
    @ApiModelProperty(value = "sap用户编码")
    private String custCode;
    @ApiModelProperty(value = "手机号")
    private String mobile;
    @ApiModelProperty(value = "功能模块；1：关联；2：替换")
    private String functionModule;
}
