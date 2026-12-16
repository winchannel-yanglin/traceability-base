package com.winchannel.traceability.basis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.user.model.UserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 用户角色中间表
 * @date 2021/4/289:42
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {
}
