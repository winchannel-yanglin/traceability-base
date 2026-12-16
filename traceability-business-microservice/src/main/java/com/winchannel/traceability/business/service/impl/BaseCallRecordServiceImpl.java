package com.winchannel.traceability.business.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.BaseCallRecordMapper;
import com.winchannel.traceability.business.service.BaseCallRecordService;
import com.winchannel.traceability.commons.domain.traceability.model.BaseCallRecord;
import org.springframework.stereotype.Service;

@Service
public class BaseCallRecordServiceImpl extends ServiceImpl<BaseCallRecordMapper, BaseCallRecord> implements BaseCallRecordService {
}
