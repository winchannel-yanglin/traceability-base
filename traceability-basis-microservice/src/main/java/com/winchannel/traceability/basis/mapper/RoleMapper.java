package com.winchannel.traceability.basis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.user.model.Role;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: user表
 * @date 2021/4/269:16
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
}
