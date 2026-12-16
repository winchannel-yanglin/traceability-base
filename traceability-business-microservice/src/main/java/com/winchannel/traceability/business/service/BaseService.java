package com.winchannel.traceability.business.service;

import com.winchannel.traceability.commons.domain.traceability.dto.BaseParamsDto;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * @author dingyanqing
 * @site 基本方法
 * @company
 * @create 2023-02-20 10:21
 */
public interface BaseService {
    /**
     *@description  校验仓库定位权限信息
     *@params
     *@return  
     *@author dyq
     *@date  2023/2/20
     */
    ResponseResult checkUserPermissionType(BaseParamsDto baseParamsDto);
    

    /**
     *@description 获取用户信息，用户主信息，用户仓库信息，校验仓库是否属于用户
     *@params
     *@return  
     *@author dyq
     *@date  2023/2/21
     */
    ResponseResult getCurrentUser(BaseParamsDto baseParamsDto);
}
