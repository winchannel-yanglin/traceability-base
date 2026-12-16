package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.InterfaceInvokLogMapper;
import com.winchannel.traceability.business.service.InterfaceInvokLogService;
import com.winchannel.traceability.commons.domain.traceability.model.InterfaceInvokLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @Auther: ly
 * @Date: 2022/07/  14/16:22
 * @Description: TODO
 */
@Service
@Slf4j
public class InterfaceInvokLogServiceImpl extends ServiceImpl<InterfaceInvokLogMapper,InterfaceInvokLog> implements InterfaceInvokLogService {

    @Override
    public void saveInterfaceInvokLog(String invokUrl, String request, String Response) {
        //保存调用日志
        InterfaceInvokLog interfaceInvokLog = new InterfaceInvokLog();
        interfaceInvokLog.setInvokUrl(invokUrl);
        interfaceInvokLog.setRequest(request);
        interfaceInvokLog.setResponse(Response);
        interfaceInvokLog.setCreatedTime(new Date());
        this.baseMapper.insert(interfaceInvokLog);
    }
}
