package com.winchannel.traceability.commons.domain.user.vo;

import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/5/1414:02
 */
@Data
public class UserPageVo implements Serializable {

    @ApiModelProperty(value = "用户id")
    private Integer id;

    @ApiModelProperty(value = "用户编码")
    private String code;

    @ApiModelProperty(value = "经销商或门店id")
    private Integer custId;

    @ApiModelProperty(value = "用户名称")
    private String name;

    @ApiModelProperty(value = "用户性别")
    private Integer sex;

    @ApiModelProperty(value = "用户手机号")
    private String mobile;

    @ApiModelProperty(value = "用户邮箱")
    private String email;

    @ApiModelProperty(value = "用户类型")
    private String type;

    @ApiModelProperty(value = "用户状态")
    private Integer status;

    @ApiModelProperty(value = "最后登录时间")
    private Date lastLoginTime;

    @ApiModelProperty(value = "用户所属经销商/门店")
    private String cuseName;

    @ApiModelProperty(value = "用户角色")
    private String roleName;

    @ApiModelProperty(value = "类型名称")
    private String typeName;

    @ApiModelProperty(value = "角色编码")
    private String roleCode;
}
