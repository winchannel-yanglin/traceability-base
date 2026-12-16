package com.winchannel.traceability.commons.domain.login.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/515:28
 */
@Data
public class LoginForB2BDto implements Serializable {

    @ApiModelProperty(value = "sap用户编码")
    private String custCode;
}
