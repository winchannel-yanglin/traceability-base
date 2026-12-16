package com.winchannel.traceability.basis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.commons.domain.user.model.Menu;
import com.winchannel.traceability.basis.mapper.MenuMapper;
import com.winchannel.traceability.basis.service.MenuService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 菜单service实现类
 * @date 2021/4/2620:47
 */
@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper,Menu> implements MenuService {


    @Override
    public List<Menu> getMuenList() {

        QueryWrapper<Menu> queryWrapper =new QueryWrapper();
        queryWrapper.eq("is_deleted",0);
        List<Menu> menusList = baseMapper.selectList(queryWrapper);
        for (Menu menu : menusList) {
            String menuCode = menu.getCode();
            menu.setHasChildren(checkMunuHasChildren(menuCode));
        }
        return menusList;
    }


    /**
     * @Description: 判断菜单是否有下级节点
     * @throws
     * @author liuhaowen
     * @date 2021/4/28 10:54
     */
    public  boolean checkMunuHasChildren(String menuCode){
        QueryWrapper<Menu> queryWrapper = new QueryWrapper();
        queryWrapper.eq("parent_code",menuCode);
        int count = baseMapper.selectCount(queryWrapper);
        return count>0;
    }

    @Override
    public List<Menu> getMuenListTree() {
        QueryWrapper<Menu> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("id");
        List<Menu> menuList = baseMapper.selectList(wrapper);
        return bulidMenu(menuList);
    }

    //把返回所有菜单list集合进行封装的方法
    public static List<Menu> bulidMenu(List<Menu> menuList) {

        //创建list集合，用于数据最终封装
        List<Menu> finalNode = new ArrayList<>();
        //把所有菜单list集合遍历，得到顶层菜单 pid=0菜单，设置level是1
        for(Menu menuNode : menuList) {
            //得到顶层菜单 parentCode=0菜单
            if("0".equals(menuNode.getParentCode())) {
                //设置顶层菜单的level是1
                menuNode.setLevel(1);
                //根据顶层菜单，向里面进行查询子菜单，封装到finalNode里面
                finalNode.add(selectChildren(menuNode,menuList));
            }
        }
        return finalNode;
    }

    private static Menu selectChildren(Menu menuNode, List<Menu> menuList) {
        //1 因为向一层菜单里面放二层菜单，二层里面还要放三层，把对象初始化
        menuNode.setChildren(new ArrayList<Menu>());

        //2 遍历所有菜单list集合，进行判断比较，比较id和pid值是否相同
        for(Menu it : menuList) {
            //判断 code和parentCode值是否相同
            if(menuNode.getCode().equals(it.getParentCode())) {
                //把父菜单的level值+1
                int level = menuNode.getLevel()+1;
                it.setLevel(level);
                //如果children为空，进行初始化操作
                if(menuNode.getChildren() == null) {
                    menuNode.setHasChildren(false);
                    menuNode.setChildren(new ArrayList<Menu>());
                }else{
                    menuNode.setHasChildren(true);
                }
                //把查询出来的子菜单放到父菜单里面
                menuNode.getChildren().add(selectChildren(it,menuList));
            }
        }
        return menuNode;
    }
}
