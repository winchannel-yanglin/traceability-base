package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "sp推送sap返回成功失败的外运单号")
@Builder
public class SpCreateInResultDataVo implements Serializable {

    @ApiModelProperty(value = "成功数据")
    private String successData;

    @ApiModelProperty(value = "失败数据")
    private String errorData;


}
