package com.winchannel.traceability.basis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.basis.service.MenuService;
import com.winchannel.traceability.basis.service.RoleMenuService;
import com.winchannel.traceability.basis.service.UserRoleService;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.user.model.Menu;
import com.winchannel.traceability.commons.domain.user.model.Role;
import com.winchannel.traceability.basis.mapper.RoleMapper;
import com.winchannel.traceability.basis.service.RoleService;
import com.winchannel.traceability.commons.domain.user.model.RoleMenu;
import com.winchannel.traceability.commons.domain.user.model.UserRole;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: user表service实现
 * @date 2021/4/269:18
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Autowired
    UserRoleService userRoleService;

    @Autowired
    RoleService roleService;

    @Autowired
    RoleMenuService roleMenuService;

    @Autowired
    MenuService menuService;


    @Override
    public List<Role> getUserRoleList(String userCode) {
        List<String> roleCodeList= new ArrayList<String>();
        QueryWrapper<UserRole> queryWrapperUserRole=new QueryWrapper();
        queryWrapperUserRole.eq("user_code",userCode);
        queryWrapperUserRole.eq("status", Constant.USER_STATUS.EFFECT);
        List<UserRole> list = userRoleService.list(queryWrapperUserRole);
        for (UserRole userRole : list) {
            roleCodeList.add(userRole.getRoleCode());
        }
        List<Role> listRole=null;
        if(roleCodeList.size()>0){
            QueryWrapper<Role> queryWrapperRole=new QueryWrapper();
            queryWrapperRole.in("code",roleCodeList);
            listRole = baseMapper.selectList(queryWrapperRole);
        }
        return listRole;
    }

    /**
    * @Description: ${todo}
    * @throws
    * @author liuhaowen
    * @date 2021/8/4 17:24
    */
    @Override
    public ResponseResult getRoleMenuByRoleId(Integer roleId) {
        Role role = roleService.getById(roleId);

        QueryWrapper<RoleMenu> qw=new QueryWrapper();
        qw.eq("role_code",role.getCode());
        qw.eq("status",Constant.USER_STATUS.EFFECT);
        List<RoleMenu> roleMenuList = roleMenuService.list(qw);
        if(roleMenuList==null|| roleMenuList.size()==0){
            // 返回菜单树
            return ResponseResult.seccess(menuService.getMuenList());
        }
        // 封装菜单code
        List<String> menuListParam=new ArrayList<>();
        for (RoleMenu roleMenu : roleMenuList) {
            menuListParam.add(roleMenu.getMenuCode());
        }
        // 查询菜单表，获取角色菜单
        QueryWrapper<Menu> queryMenuWrapper=new QueryWrapper();
        queryMenuWrapper.in("code",menuListParam);
        List<Menu> menuList = menuService.list(queryMenuWrapper);

        List<String> roleMenuCodeList = new ArrayList<>();
        for (Menu menu : menuList) {
            roleMenuCodeList.add(menu.getCode());
        }
        List<Menu> muenList = menuService.getMuenList();
        for (Menu menu : muenList) {
            String menuCode = menu.getCode();
            menu.setHasAuth(roleMenuCodeList.contains(menuCode));
        }
        return ResponseResult.seccess(muenList);
    }

    @Override
    public ResponseResult getRoleMenuByRoleCode(String roleCode) {
        QueryWrapper<RoleMenu> qw=new QueryWrapper();
        qw.eq("role_code",roleCode);
        qw.eq("status",Constant.USER_STATUS.EFFECT);
        List<RoleMenu> roleMenuList = roleMenuService.list(qw);
        if(roleMenuList==null|| roleMenuList.size()==0){
            return ResponseResult.seccess(null);
        }
        List<String> menuListParam=new ArrayList<>();
        for (RoleMenu roleMenu : roleMenuList) {
            menuListParam.add(roleMenu.getMenuCode());
        }
        return ResponseResult.seccess(menuListParam);
    }
}
