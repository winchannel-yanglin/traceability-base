package com.winchannel.traceability.business.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.OrderNoRecordMapper;
import com.winchannel.traceability.business.service.OrderNoRecordService;
import com.winchannel.traceability.commons.domain.traceability.model.OrderNoRecord;
import org.springframework.stereotype.Service;

@Service
public class OrderNoRecordServiceImpl extends ServiceImpl<OrderNoRecordMapper, OrderNoRecord> implements OrderNoRecordService {
}
