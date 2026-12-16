package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceSpTransferRecordPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceSpTransferRecord;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface TraceSpTransferRecordService extends IService<TraceSpTransferRecord> {
    ResponseResult RefreshTraceSpTransferRecord(String refreshType);

    ResponseResult TraceSpTransferRecordPage(TraceSpTransferRecordPageDto traceSpTransferRecordPageDto);

    void downloadTraceSpTransferRecord(TraceSpTransferRecordPageDto traceSpTransferRecordPageDto);

    void downloadTraceSpTransferRecordTemplate() throws IOException;

    ResponseResult ImportTraceSpTransferRecordTemplate(MultipartFile multipartFile) throws IOException;
}
