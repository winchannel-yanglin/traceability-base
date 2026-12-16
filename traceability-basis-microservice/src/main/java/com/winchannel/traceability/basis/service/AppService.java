package com.winchannel.traceability.basis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.app.model.App;
import com.winchannel.traceability.commons.domain.app.vo.AppVo;

/**
 * @author ljs
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/8
 */
public interface AppService extends IService<App> {
    /**
     * @throws
     * @Description:  获取app版本信息
     * @author ljs
     * @date 2021/7/8
     */
    AppVo getAppVersion(String lastVersion);
}
