package com.winchannel.traceability.business.controller;

import com.winchannel.traceability.business.service.TraceMdmImportFileLogService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceImportFileLogListPageDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 导入文件
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/traceImportFileLog")
@Api(tags = "二维码、条形码、qr与oe关系查询信息")
public class TraceImportFileLogController {

    @Autowired
    TraceMdmImportFileLogService traceMdmImportFileLogService;

    /**
     * @Description: 分页查询条形码主数据
     */
    @ApiOperation(value = "分页查询条形码主数据", notes = "分页查询条形码主数据", produces = "application/json")
    @PostMapping(value = "/traceMdmImportFileLogListPage")
    public ResponseResult traceMdmImportFileLogListPage(@RequestBody TraceImportFileLogListPageDto traceImportFileLogListPageDto) {
        return traceMdmImportFileLogService.traceMdmImportFileLogListPage(traceImportFileLogListPageDto);
    }

}
