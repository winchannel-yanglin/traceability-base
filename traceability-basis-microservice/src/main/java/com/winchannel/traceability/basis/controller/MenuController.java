package com.winchannel.traceability.basis.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import com.winchannel.traceability.commons.domain.user.model.Menu;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.basis.service.MenuService;
import com.winchannel.traceability.basis.util.UniqueCode;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 菜单接口
 * @date 2021/4/2620:53
 */
@RestController
@Slf4j
@RequestMapping(value = "api/traceability/menu")
@Api(tags = "菜单管理")
public class MenuController {

    @Autowired
    MenuService menuService;


    /**
     * @Description: 创建菜单接口
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @PostMapping(value = "/createOrUpdateMenu")
    @ApiOperation(value="创建菜单接口", notes="创建菜单接口",produces = "application/json")
    public ResponseResult createOrUpdateMenu(@RequestBody Menu menu){
        try {
            if(menu.getId()==null){
                menu.setCode(UniqueCode.retIncrCode("menu"));
            }
            if(StringUtils.isBlank(menu.getParentCode())){
                menu.setParentCode("0");
            }
            menuService.saveOrUpdate(menu);
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 根据id获取菜单信息
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:26
     */
    @ApiOperation(value="根据id获取菜单信息", notes="根据id获取菜单信息",produces = "application/json")
    @PostMapping(value = "/getMenuById/{id}")
    public ResponseResult getMenuById(@PathVariable Integer id){
        try {
            Menu byId = menuService.getById(id);
            return new ResponseResult(byId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 逻辑删除菜单
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @ApiOperation(value="逻辑删除菜单", notes="逻辑删除菜单",produces = "application/json")
    @PostMapping(value = "/deletedMenuById/{id}")
    public ResponseResult deletedMenuById(@PathVariable Integer id){
        try {
            menuService.removeById(id);
            return new ResponseResult(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 分页查询菜单
     * @throws
     * @author liuhaowen
     * @date 2021/4/26 9:22
     */
    @ApiOperation(value="分页查询菜单", notes="分页查询菜单",produces = "application/json")
    @PostMapping(value = "/getMenuListPage")
    public ResponseResult getMenuListPage(@RequestBody PageInfo pageInfo){
        try {
            Integer pageNum=pageInfo.getPageNum()==null?1:pageInfo.getPageNum();
            Integer pageSize=pageInfo.getPageSize()==null?20:pageInfo.getPageSize();
            Page<Menu> page=new Page(pageNum,pageSize);
            Page<Menu> pageList = menuService.page(page);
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
    @ApiOperation(value="查询出全部数据", notes="查询出全部数据",produces = "application/json")
    @PostMapping(value = "/getMenuList")
    public ResponseResult getMenuList(){
        try {
            List<Menu> list = menuService.list();
            return new ResponseResult(list);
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
    @ApiOperation(value="查询出全部数据(树形结构)", notes="查询出全部数据(树形结构)",produces = "application/json")
    @PostMapping(value = "/getMuenListTree")
    public ResponseResult getMuenListTree(){
        try {
            List<Menu> list = menuService.getMuenListTree();
            return new ResponseResult(list);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
}
