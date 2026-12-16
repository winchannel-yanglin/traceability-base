package com.winchannel.traceability.commons.domain.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 角色菜单
 * @date 2021/4/2911:08
 */
@Data
public class RoleMenuDto implements Serializable {

    @ApiModelProperty(value = "角色编码")
    private String roleCode;
    @ApiModelProperty(value = "菜单编码集合")
    private List<String> menuCodeList;
}
