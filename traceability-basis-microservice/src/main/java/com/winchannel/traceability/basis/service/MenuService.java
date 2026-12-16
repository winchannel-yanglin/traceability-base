package com.winchannel.traceability.basis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.user.model.Menu;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 菜单service
 * @date 2021/4/2620:46
 */
public interface MenuService extends IService<Menu> {

    List<Menu> getMuenList();
    List<Menu> getMuenListTree();
}
