package com.winchannel.traceability.business.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.winchannel.traceability.business.service.TraceRtmOrderTimeRecordService;
import com.winchannel.traceability.commons.domain.traceability.dto.OrderTimeRecordDto;
import com.winchannel.traceability.commons.domain.traceability.dto.PrinterDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceRtmOrderTimeRecord;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Auther: ly
 * @Date: 2022/03/  09/12:38
 * @Description: TODO
 */
@RestController
@Slf4j
@RequestMapping(value = "/app/traceability/rtmOrderTime")
@Api(tags = "打印机操作PC")
public class TraceRtmOrderTimeRecordController {
    @Autowired
    TraceRtmOrderTimeRecordService traceRtmOrderTimeRecordService;

    @ApiOperation(value = "打印标签报表", notes = "打印标签报表", produces = "application/json")
    @PostMapping(value = "/getPageList")
    public ResponseResult<IPage<TraceRtmOrderTimeRecord>> getPageList(@Validated @RequestBody OrderTimeRecordDto orderTimeRecordDto) {
        try {
            log.info("打印标签报表-getPageList-请求: " + orderTimeRecordDto);

            return ResponseResult.seccess(traceRtmOrderTimeRecordService.getPageList(orderTimeRecordDto));
        } catch (Exception e) {
            log.error("getPageList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @ApiOperation(value = "打印标签按钮", notes = "打印标签按钮", produces = "application/json")
    @PostMapping(value = "/tscPrinter")
    public ResponseResult tscPrinter(@Validated @RequestBody PrinterDto printerDto) {
        try {
            log.info("打印标签报表-getPageList-请求: " + printerDto);
            traceRtmOrderTimeRecordService.tscPrinter(printerDto);
            return ResponseResult.seccess();
        } catch (Exception e) {
            log.error("tscPrinter error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }
}
