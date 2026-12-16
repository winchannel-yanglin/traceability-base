package com.winchannel.traceability.basis.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.basis.mapper.AppMapper;
import com.winchannel.traceability.basis.service.AppService;
import com.winchannel.traceability.commons.domain.app.model.App;
import com.winchannel.traceability.commons.domain.app.vo.AppVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author ljs
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/8
 */
@Service
@Slf4j
public class AppServiceImpl extends ServiceImpl<AppMapper, App> implements AppService {
    /**
     * @throws
     * @Description:  获取app版本信息
     * @author ljs
     * @date 2021/7/8
     */
    @Override
    public AppVo getAppVersion(String lastVersion) {
        log.info("AppServiceImpl-getAppVersion请求:" + lastVersion);
        QueryWrapper<App> queryWrapper = new QueryWrapper();
        queryWrapper.eq("grp", "Android");
        queryWrapper.eq("platform", "winretailsaler");
        App bean = this.getOne(queryWrapper);
        AppVo AppVo = null;
        if (StringUtils.isBlank(lastVersion)) {
            return AppVo;
        }
        if (Objects.isNull(bean)) {
            return AppVo;
        }
        //传入版本大于库版本或者等于时返回
        if(lastVersion.compareTo(bean.getLastVersion())>0||bean.getLastVersion().equalsIgnoreCase(lastVersion)){
            return  AppVo;
        }
        AppVo = new AppVo();
        AppVo.setLastVersion(bean.getLastVersion());
        AppVo.setSoftwarePath(bean.getSoftwarePath());
        AppVo.setTips(bean.getTips());
        AppVo.setForce(bean.getForce());
        return AppVo;
    }
}
