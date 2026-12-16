package com.winchannel.traceability.commons.domain.user.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 用户表
 * @date 2021/4/2516:24
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("base_user")
public class User extends Base implements Serializable {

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

    @ApiModelProperty(value = "最后登录时间")
    private Date lastLoginTime;

    @ApiModelProperty(value = "图片url")
    private String pictureUrl;

    @ApiModelProperty(value = "上传日志控制开关 0 开启 1关闭")
    private String isUploadLogs;
}
