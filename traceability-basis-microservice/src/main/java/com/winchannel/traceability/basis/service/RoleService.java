package com.winchannel.traceability.basis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.user.model.Role;
import com.winchannel.traceability.commons.response.ResponseResult;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 角色管理service
 * @date 2021/4/2517:20
 */
public interface RoleService extends IService<Role> {

    List<Role> getUserRoleList(String userCode);
    ResponseResult getRoleMenuByRoleId( Integer roleId);
    ResponseResult getRoleMenuByRoleCode(String roleCode);
}
