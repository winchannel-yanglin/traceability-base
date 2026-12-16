package com.winchannel.traceability.commons.domain.user.model;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * @Description: 角色实体类
 * @date 2021/4/2611:27
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("base_role")
public class Role extends Base implements Serializable {
    @ApiModelProperty(value = "角色编码")
    private String code;
    @ApiModelProperty(value = "角色名称")
    private String name;
    @ApiModelProperty(value = "角色描述")
    private String roleDesc;
    @ApiModelProperty(value = "角色类型")
    private String type;
    @ApiModelProperty(value = "角色状态")
    private Integer status;

    @ApiModelProperty(value = "是否有此角色权限 ")
    @TableField(exist = false)
    private boolean hasAuth;

}
