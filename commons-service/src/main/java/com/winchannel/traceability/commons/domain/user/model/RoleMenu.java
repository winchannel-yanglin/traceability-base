package com.winchannel.traceability.commons.domain.user.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 角色菜单中间表
 * @date 2021/4/2617:03
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("base_role_menu")
public class RoleMenu extends Base implements Serializable {
    @ApiModelProperty(value = "菜单编码")
    private String menuCode;
    @ApiModelProperty(value = "角色编码")
    private String roleCode;
    @ApiModelProperty(value = "状态 0启用 1禁用 ")
    private Integer status;
}
