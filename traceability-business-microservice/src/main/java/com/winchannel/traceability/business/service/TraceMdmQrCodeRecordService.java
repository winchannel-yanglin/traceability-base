package com.winchannel.traceability.business.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeRecord;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lijiasen
 * @since 2021-06-02
 */
public interface TraceMdmQrCodeRecordService extends IService<TraceMdmQrCodeRecord> {
    int insertBatch(List<TraceMdmQrCodeRecord> traceMdmQrCodeRecord);

}
