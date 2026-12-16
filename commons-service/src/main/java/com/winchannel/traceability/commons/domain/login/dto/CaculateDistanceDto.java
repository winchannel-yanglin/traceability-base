package com.winchannel.traceability.commons.domain.login.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/2821:16
 */
@Data
public class CaculateDistanceDto implements Serializable {

    @ApiModelProperty(value = "经度")
    private String gpsLon;

    @ApiModelProperty(value = "维度")
    private String gpsLat;

    @ApiModelProperty(value = "sap用户编码")
    private String custCode;

    @ApiModelProperty(value = "手机号")
    private String mobile;

    @ApiModelProperty(value = "功能模块；1：关联；2：替换")
    private String functionModule;
}
