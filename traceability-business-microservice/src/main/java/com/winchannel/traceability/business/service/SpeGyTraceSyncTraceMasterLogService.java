package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncTraceMasterLog;

/**
 * @author haohaifeng
 * @version 1.0.0 <br/>
 * @ClassName: SpeGyTraceSyncTraceMasterLogService <br/>
 * @Description: <br/>
 * @createdTime: 2025/9/4 <br/>
 * @updatedTime：
 * @since 1.0.0
 * <p>
 * <p>
 * Copyright (c) 2025, cloud All Rights Reserved.
 */
public interface SpeGyTraceSyncTraceMasterLogService extends IService<SpeGyTraceSyncTraceMasterLog> {
    void saveExDataLog(SpeGyTraceSyncTraceMasterLog speGyTraceSyncTraceMasterLog);

    SpeGyTraceSyncTraceMasterLog getByMainId(Long id);
}
