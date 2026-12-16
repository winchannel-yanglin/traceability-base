package com.winchannel.traceability.commons.domain.app.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AppVo {
    @ApiModelProperty(value = "当前版本")
    private String lastVersion;

    @ApiModelProperty(value = "下载地址")
    private String softwarePath;

    @ApiModelProperty(value = "升级内容")
    private String tips;

    @ApiModelProperty(value = "强制升级  1是 2否")
    private String force;
}
