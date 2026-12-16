package com.winchannel.traceability.basis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.user.dto.UserRoleDto;
import com.winchannel.traceability.commons.domain.user.model.UserRole;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 用户角色
 * @date 2021/4/289:43
 */
public interface UserRoleService extends IService<UserRole> {


    ResponseResult saveUserRoleList(UserRoleDto userRoleDto);
}
