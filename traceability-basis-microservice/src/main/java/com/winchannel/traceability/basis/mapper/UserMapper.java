package com.winchannel.traceability.basis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserPageVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: user表
 * @date 2021/4/269:16
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 自定义分页
    IPage<UserPageVo> getUserListPage(Page<?> page, @Param("query")String query,@Param("userDataPermission") String userDataPermission);
}
