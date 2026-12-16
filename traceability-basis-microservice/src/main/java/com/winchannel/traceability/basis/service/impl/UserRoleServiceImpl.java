package com.winchannel.traceability.basis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.user.dto.UserRoleDto;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.model.UserRole;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.basis.mapper.UserRoleMapper;
import com.winchannel.traceability.basis.service.UserRoleService;
import com.winchannel.traceability.basis.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 用户角色实现类
 * @date 2021/4/289:44
 */
@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements UserRoleService {

    @Autowired
    UserService userService;
    @Override
    public ResponseResult saveUserRoleList(UserRoleDto userRoleDto) {
        String userCode = userRoleDto.getUserCode();
        List<String> roleCodeList = userRoleDto.getRoleCodeList();
        if(StringUtil.isEmpty(userCode)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_2005,Constant.MESSAGE.CODE_2005);
        }
        QueryWrapper<User> queryWrapper=new QueryWrapper();
        queryWrapper.eq("code",userCode);
        User user = userService.getOne(queryWrapper);
        if(user==null){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_2006,Constant.MESSAGE.CODE_2006);
        }
        QueryWrapper<UserRole> queryWrapperUserRole=new QueryWrapper();
        queryWrapperUserRole.eq("user_code",userCode);
        UserRole userRole=new UserRole();
        userRole.setStatus(Constant.USER_STATUS.NOT_EFFECT);
        baseMapper.update(userRole,queryWrapperUserRole);
        if(roleCodeList.size()>0){
            for (String s : roleCodeList) {
                QueryWrapper<UserRole> saveWrapperUserRole=new QueryWrapper();
                saveWrapperUserRole.eq("user_code",userCode);
                saveWrapperUserRole.eq("role_code",s);
                UserRole userRoleUpdate = baseMapper.selectOne(saveWrapperUserRole);
                if(userRoleUpdate!=null){
                    userRoleUpdate.setStatus(Constant.USER_STATUS.EFFECT);
                    baseMapper.updateById(userRoleUpdate);
                }else{
                    UserRole userRoleSave =new UserRole();
                    userRoleSave.setStatus(Constant.USER_STATUS.EFFECT);
                    userRoleSave.setRoleCode(s);
                    userRoleSave.setUserCode(userCode);
                    baseMapper.insert(userRoleSave);
                }
            }
        }
        return new ResponseResult();
    }
}
