package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.SpeGyTraceSyncTraceMasterLogMapper;
import com.winchannel.traceability.business.service.SpeGyTraceSyncTraceMasterLogService;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncTraceMasterLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author haohaifeng
 * @version 1.0.0 <br/>
 * @ClassName: SpeGyTraceSyncTraceMasterLogServiceImpl <br/>
 * @Description: <br/>
 * @createdTime: 2025/9/4 <br/>
 * @updatedTime：
 * @since 1.0.0
 * <p>
 * <p>
 * Copyright (c) 2025, cloud All Rights Reserved.
 */
@Slf4j
@Service
public class SpeGyTraceSyncTraceMasterLogServiceImpl extends ServiceImpl<SpeGyTraceSyncTraceMasterLogMapper, SpeGyTraceSyncTraceMasterLog> implements SpeGyTraceSyncTraceMasterLogService {
    @Override
    public void saveExDataLog(SpeGyTraceSyncTraceMasterLog speGyTraceSyncTraceMasterLog) {
        log.info("exec saveExDataLog");
        Date now = new Date();
        speGyTraceSyncTraceMasterLog.setLogCreated(now);
        speGyTraceSyncTraceMasterLog.setLogUpdated(now);
        save(speGyTraceSyncTraceMasterLog);
    }

    @Override
    public SpeGyTraceSyncTraceMasterLog getByMainId(Long mainId) {
        LambdaQueryWrapper<SpeGyTraceSyncTraceMasterLog> lqw = new LambdaQueryWrapper();
        lqw.eq(SpeGyTraceSyncTraceMasterLog::getId, mainId);
        List<SpeGyTraceSyncTraceMasterLog> list = list(lqw);
        if (list != null && list.size()>0) {
            return list.get(0);
        }
        return null;
    }
}
