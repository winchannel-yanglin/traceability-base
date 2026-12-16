package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.commons.domain.traceability.dto.GetSelectTraceMdmOperationRecordDto;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceMdmOperationRecordDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmOperationRecord;
import com.winchannel.traceability.commons.response.ResponseResult;

import java.util.Map;

public interface TraceMdmOperationRecordService  extends IService<TraceMdmOperationRecord> {


    ResponseResult getSelectTraceMdmOperationRecord(GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto,String pageType) throws JsonProcessingException;

    void downloadTraceMdmOperationRecord(GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto) throws JsonProcessingException;

     void sysnTraceMdmOperationRecordFile() throws Exception;

    ResponseResult getSelectTraceMdmOperationRecordList(GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto, String pageType) throws JsonProcessingException;

    void downloadTraceMdmOperationRecordList(GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto) throws JsonProcessingException;
}
