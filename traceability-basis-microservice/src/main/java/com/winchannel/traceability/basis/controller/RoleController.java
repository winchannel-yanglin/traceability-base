package com.winchannel.traceability.basis.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import com.winchannel.traceability.commons.domain.user.dto.RoleMenuDto;
import com.winchannel.traceability.commons.domain.user.model.Role;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.basis.service.RoleMenuService;
import com.winchannel.traceability.basis.service.RoleService;
import com.winchannel.traceability.basis.util.UniqueCode;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 角色接口
 * @date 2021/4/2615:00
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/role")
@Api(tags = "角色管理")
public class RoleController {

    @Autowired
    RoleService roleService;
    @Autowired
    RoleMenuService roleMenuService;

    /**
     * @Description: 创建角色
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @ApiOperation(value="创建或修改角色", notes="创建或修改角色",produces = "application/json")
    @PostMapping(value = "/createOrUpdateRole")
    public ResponseResult createOrUpdateRole(@RequestBody Role role){
        try {
            if(role.getId()==null){
                role.setCode(UniqueCode.retIncrCode("role"));
            }
            boolean save = roleService.saveOrUpdate(role);
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 根据id获取角色信息
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:26
     */
    @ApiOperation(value=" 根据id获取角色信息", notes=" 根据id获取角色信息",produces = "application/json")
    @PostMapping(value = "/getRoleById/{id}")
    public ResponseResult getRoleById(@PathVariable Integer id){
        try {
            Role byId = roleService.getById(id);
            return new ResponseResult(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 逻辑删除角色
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @ApiOperation(value=" 删除角色", notes=" 逻辑删除角色",produces = "application/json")
    @PostMapping(value = "/deletedRoleById/{id}")
    public ResponseResult deletedRoleById(@PathVariable Integer id){
        try {
            boolean b = roleService.removeById(id);
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 分页查询角色
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @ApiOperation(value="分页查询角色", notes="分页查询角色",produces = "application/json")
    @PostMapping(value = "/getRoleListPage")
    public ResponseResult getRoleListPage(@RequestBody PageInfo pageInfo){
        try {
            Integer pageNum=pageInfo.getPageNum()==null?1:pageInfo.getPageNum();
            Integer pageSize=pageInfo.getPageSize()==null?20:pageInfo.getPageSize();
            Page<Role> page=new Page(pageNum,pageSize);
            Page<Role> pageList = roleService.page(page);
            return new ResponseResult(pageList);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description:  查询出全部数据（isDeleted=false）
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 15:11
     */
    @ApiOperation(value="查询出全部数据", notes="查询出全部数据（isDeleted=false）",produces = "application/json")
    @PostMapping(value = "/getRoleList")
    public ResponseResult getRoleList(){
        try {
            List<Role> list = roleService.list();
            return new ResponseResult(list);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 更新或保存角色菜单
     * @throws
     * @author liuhaowen
     * @date 2021/4/29 11:06
     */
    @ApiOperation(value="更新或保存角色菜单", notes="更新或保存角色菜单",produces = "application/json")
    @PostMapping(value = "/saveOrUpdateRoleMenu")
    public ResponseResult saveOrUpdateRoleMenu(@RequestBody RoleMenuDto roleMenuDto){
        try {
            ResponseResult responseResult = roleMenuService.saveRoleMenuList(roleMenuDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value="根据角色id获取角色菜单", notes="根据角色id获取角色菜单",produces = "application/json")
    @PostMapping(value = "/getRoleMenuByRoleId/{roleId}")
    public ResponseResult getRoleMenuByRoleId(@PathVariable Integer roleId){
        try {
            ResponseResult roleMenuByRoleId = roleService.getRoleMenuByRoleId(roleId);
            return roleMenuByRoleId;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value="根据角色Code获取角色菜单", notes="根据角色Code获取角色菜单",produces = "application/json")
    @PostMapping(value = "/getRoleMenuByRoleCode/{roleCode}")
    public ResponseResult getRoleMenuByRoleCode(@PathVariable String roleCode){
        try {
            ResponseResult roleMenuByRoleId = roleService.getRoleMenuByRoleCode(roleCode);
            return roleMenuByRoleId;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
}
