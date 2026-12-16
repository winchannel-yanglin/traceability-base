package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.TraceMdmQrCodeRecordMapper;
import com.winchannel.traceability.business.service.TraceMdmQrCodeRecordService;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeRecord;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author lijiasen
 * @since 2021-06-02
 */
@Service
public class TraceMdmQrCodeRecordServiceImpl extends ServiceImpl<TraceMdmQrCodeRecordMapper, TraceMdmQrCodeRecord> implements TraceMdmQrCodeRecordService {

    @Override
    public int insertBatch(List<TraceMdmQrCodeRecord> traceMdmQrCodeRecord) {
        return this.baseMapper.insertBatch(traceMdmQrCodeRecord);
    }
}
