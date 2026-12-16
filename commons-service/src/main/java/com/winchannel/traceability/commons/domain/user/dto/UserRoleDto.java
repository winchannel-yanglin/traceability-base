package com.winchannel.traceability.commons.domain.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/4/2910:31
 */
@Data
public class UserRoleDto implements Serializable {
    @ApiModelProperty(value = "用户编码")
    private String userCode;
    @ApiModelProperty(value = "角色编码集合")
    private List<String> roleCodeList;
}
