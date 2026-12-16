package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceImportFileLogListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmImportFileLog;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * <p>
 *  服务类
 * </p>
 */
public interface TraceMdmImportFileLogService extends IService<TraceMdmImportFileLog> {


    ResponseResult traceMdmImportFileLogListPage(TraceImportFileLogListPageDto traceImportFileLogListPageDto);
}
