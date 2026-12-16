package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.commons.domain.traceability.dto.AddOrderTimeRecordDto;
import com.winchannel.traceability.commons.domain.traceability.dto.OrderTimeRecordDto;
import com.winchannel.traceability.commons.domain.traceability.dto.PrinterDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceRtmOrderTimeRecord;
import com.winchannel.traceability.commons.response.ResponseResult;

import java.util.List;

public interface TraceRtmOrderTimeRecordService extends IService<TraceRtmOrderTimeRecord> {

    ResponseResult addOrderTimeRecord(String callType) throws Exception;


    IPage<TraceRtmOrderTimeRecord> getPageList(OrderTimeRecordDto orderTimeRecordDto) throws JsonProcessingException;

    void tscPrinter(PrinterDto printerDto);

    ResponseResult syncOrderTimeRecord(AddOrderTimeRecordDto addOrderTimeRecordDto);
}
