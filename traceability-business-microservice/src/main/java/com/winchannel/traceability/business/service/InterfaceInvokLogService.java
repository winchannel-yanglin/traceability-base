package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.model.InterfaceInvokLog;

/**
 * @Auther: ly
 * @Date: 2022/07/  14/16:21
 * @Description: TODO
 */
public interface InterfaceInvokLogService  extends IService<InterfaceInvokLog> {


    void saveInterfaceInvokLog(String invokUrl,String request,String Response);

}
