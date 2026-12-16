package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.SpoutTraceTransDTO;
import com.winchannel.traceability.commons.domain.traceability.model.SpoutTraceTrans;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dyq
 * @since 2023-02-10
 */
public interface ISpoutTraceTransService extends IService<SpoutTraceTrans> {
    
    /**
     *@description 查询
     *@params
     *@return  
     *@author dyq
     *@date  2023-02-10
     */
    ResponseResult listPage(SpoutTraceTransDTO spoutTraceTransDTO);
    /**
     *@description 下载
     *@params
     *@return  
     *@author dyq
     *@date  2023-02-10
     */
    void downloadSpoutTraceData(SpoutTraceTransDTO spoutTraceTransDTO);

}
