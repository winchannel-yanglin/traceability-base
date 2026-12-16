package com.winchannel.traceability.commons.domain.login.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 退出登录Dto
 * @date 2021/4/2819:03
 */
@Data
public class LoginOutDto implements Serializable {
    @ApiModelProperty(value = "用户手机号")
    private String code;
}
