package com.winchannel.traceability.commons.domain.user.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 菜单实体类
 * @date 2021/4/2616:57
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("base_menu")
public class Menu extends Base implements Serializable {
    @ApiModelProperty(value = "菜单编码")
    private String code;

    @ApiModelProperty(value = "菜单名称")
    private String name;

    @ApiModelProperty(value = "菜单地址")
    private String url;

    @ApiModelProperty(value = "菜单图标")
    private String iconUrl;

    @ApiModelProperty(value = "菜单编码")
    private String parentCode;

    @ApiModelProperty(value = "菜单类型 1菜单 2按钮")
    private Integer type;

    @ApiModelProperty(value = "菜单类型 1启用 2禁用")
    private Integer status;

    @ApiModelProperty(value = "是否存在子节点")
    @TableField(exist = false)
    private boolean hasChildren;

    @ApiModelProperty(value = "是否有此菜单权限")
    @TableField(exist = false)
    private boolean hasAuth;

    @ApiModelProperty(value = "下级")
    @TableField(exist = false)
    private List<Menu> children;

    @ApiModelProperty(value = "层级")
    @TableField(exist = false)
    private Integer level;
}
