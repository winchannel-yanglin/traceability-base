package com.winchannel.traceability.basis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.user.dto.RoleMenuDto;
import com.winchannel.traceability.commons.domain.user.model.Role;
import com.winchannel.traceability.commons.domain.user.model.RoleMenu;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.basis.mapper.RoleMenuMapper;
import com.winchannel.traceability.basis.service.RoleMenuService;
import com.winchannel.traceability.basis.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 角色菜单
 * @date 2021/4/2810:03
 */
@Service
public class RoleMenuServiceImpl extends ServiceImpl<RoleMenuMapper, RoleMenu> implements RoleMenuService {

    @Autowired
    RoleService roleService;
    @Override
    public ResponseResult saveRoleMenuList(RoleMenuDto roleMenuDto) {
        String roleCode = roleMenuDto.getRoleCode();
        List<String> menuCodeList = roleMenuDto.getMenuCodeList();
        if(StringUtil.isEmpty(roleCode)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_2005,Constant.MESSAGE.CODE_2005);
        }
        QueryWrapper<Role> queryWrapper=new QueryWrapper();
        queryWrapper.eq("code",roleCode);
        Role role = roleService.getOne(queryWrapper);
        if(role==null){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_2007,Constant.MESSAGE.CODE_2007);
        }
        QueryWrapper<RoleMenu> queryWrapperUserRole=new QueryWrapper();
        queryWrapperUserRole.eq("role_code",roleCode);
        RoleMenu roleMenu=new RoleMenu();
        roleMenu.setStatus(Constant.USER_STATUS.NOT_EFFECT);
        baseMapper.update(roleMenu,queryWrapperUserRole);
        if(menuCodeList.size()>0){
            for (String s : menuCodeList) {
                QueryWrapper<RoleMenu> saveWrapperUserRole=new QueryWrapper();
                saveWrapperUserRole.eq("role_code",roleCode);
                saveWrapperUserRole.eq("menu_code",s);
                RoleMenu roleMenuUpdate = baseMapper.selectOne(saveWrapperUserRole);
                if(roleMenuUpdate!=null){
                    roleMenuUpdate.setStatus(Constant.USER_STATUS.EFFECT);
                    baseMapper.updateById(roleMenuUpdate);
                }else{
                    RoleMenu roleMenuSave =new RoleMenu();
                    roleMenuSave.setStatus(Constant.USER_STATUS.EFFECT);
                    roleMenuSave.setRoleCode(roleCode);
                    roleMenuSave.setMenuCode(s);
                    baseMapper.insert(roleMenuSave);
                }
            }
        }

        return new ResponseResult();
    }
}
