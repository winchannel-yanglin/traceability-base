package com.winchannel.traceability.commons.domain.login.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 登录VO
 * @date 2021/4/2717:22
 */
@Data
public class LoginDto implements Serializable {
    @ApiModelProperty(value = "用户手机号")
    private String mobile;
    @ApiModelProperty(value = "用户密码")
    private String password;
    @ApiModelProperty(value = "当前版本")
    private String lastVersion;

    @ApiModelProperty(value = "密码是否进行加密验证")
    private boolean isPwdEncryptedVerify = true;
}
