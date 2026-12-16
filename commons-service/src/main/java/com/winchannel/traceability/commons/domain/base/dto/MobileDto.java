package com.winchannel.traceability.commons.domain.base.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liuhaowen
 * 接收手机端参数
 * 手机端接口继承该类
 * @Description:
 * @date 2021/5/1110:37
 */
@Data
public class MobileDto implements Serializable {
    @ApiModelProperty(value = "did号")
    private String did;

    @ApiModelProperty(value = "租户ID(winretailsaler(门店).winretaildealer(经销商).winretailsr(业代))")
    private String grp;

    @ApiModelProperty(value = "维度")
    private String lat;

    @ApiModelProperty(value = "经度")
    private String lon;

    @ApiModelProperty(value = "坐标类型经度")
    private String coordinateType;

    @ApiModelProperty(value = "token")
    private String token;

    @ApiModelProperty(value = "版本号")
    private String ver;
}
