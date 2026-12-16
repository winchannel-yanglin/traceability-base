package com.winchannel.traceability.business.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeVer;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
public interface TraceMdmQrCodeVerService extends IService<TraceMdmQrCodeVer> {
    void syncVerDate();
}
