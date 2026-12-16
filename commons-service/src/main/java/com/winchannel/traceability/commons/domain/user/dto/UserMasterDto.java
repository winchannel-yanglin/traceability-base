package com.winchannel.traceability.commons.domain.user.dto;

import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.user.model.CustomerGps;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 主数据同步
 * @date 2021/6/1913:48
 */
@Data
public class UserMasterDto implements Serializable {

    @NotBlank(message = "手机号不可为空!")
    @ApiModelProperty(value = "手机号")
    private String mobile;

    @ApiModelProperty(value = "邮箱")
    private String email;

    @NotBlank(message = "门店、SP、CDC的code不可为空!")
    @ApiModelProperty(value = "门店、SP、CDC的code")
    private String custCode;

    @NotBlank(message = "门店、SP、CDC的类型不可为空!")
    @ApiModelProperty(value = "门店、SP、CDC的类型")
    private String custType;

    @NotBlank(message = "门店、SP、CDC的名称不可为空!")
    @ApiModelProperty(value = "门店、SP、CDC的名称")
    private String custName;

    @NotBlank(message = "仓库名城不可为空!")
    @ApiModelProperty(value = "仓库名称")
    private String factoryName;

    @NotBlank(message = "仓库地址不可为空!")
    @ApiModelProperty(value = "仓库地址")
    private String factoryAddress;

    @ApiModelProperty(value = "上级sapCodes属于那个sp下的门店")
    private String parent;

    @ApiModelProperty(value = "SP和 SHIPTOcode关系")
    private String rtmPlant;


}
