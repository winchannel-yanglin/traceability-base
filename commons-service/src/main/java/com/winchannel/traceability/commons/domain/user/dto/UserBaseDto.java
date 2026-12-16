package com.winchannel.traceability.commons.domain.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserBaseDto  implements Serializable {


    @ApiModelProperty(value = "custCode")
    private String custCode;

    @ApiModelProperty(value = "用户编码")
    private String code;

    @ApiModelProperty(value = "经销商或门店id")
    private Integer custId;

    @ApiModelProperty(value = "用户名称")
    private String name;

    @ApiModelProperty(value = "用户性别 1男 2 女")
    private Integer sex;

    @ApiModelProperty(value = "用户手机号")
    private String mobile;

    @ApiModelProperty(value = "用户邮箱")
    private String email;

    @ApiModelProperty(value = "用户类型")
    private String type;

    @ApiModelProperty(value = "用户状态")
    private Integer status;

    @ApiModelProperty(value = "登录密码")
    private String password;
}
