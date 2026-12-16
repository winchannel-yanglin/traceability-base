package com.winchannel.traceability.basis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.user.dto.RoleMenuDto;
import com.winchannel.traceability.commons.domain.user.model.RoleMenu;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 角色菜单中间表
 * @date 2021/4/2810:02
 */
public interface RoleMenuService extends IService<RoleMenu> {
    ResponseResult saveRoleMenuList(RoleMenuDto roleMenuDto);
}
