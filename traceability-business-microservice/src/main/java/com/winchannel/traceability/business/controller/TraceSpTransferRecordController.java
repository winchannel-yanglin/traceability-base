package com.winchannel.traceability.business.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.winchannel.traceability.business.service.TraceSpTransferRecordService;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceSpTransferRecordPageDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/spTransferRecord")
@Api(tags = "服务商仓库转库报表相关")
public class TraceSpTransferRecordController {
    @Autowired
    TraceSpTransferRecordService traceSpTransferRecordService;


    @Autowired
    StringRedisTemplate stringRedisTemplate;

    /**
     * @throws
     * @Description: 服务商转库报表刷新
     * @author ljs
     * @date 2022/5/18
     */
    @PostMapping(value = "/refreshTraceSpTransferRecord")
    @ApiOperation(value = "服务商转库报表刷新", notes = "服务商转库报表刷新", produces = "application/json")
    public ResponseResult RefreshTraceSpTransferRecord() {
        String lockkey = "schedule_refresh:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if (!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            return traceSpTransferRecordService.RefreshTraceSpTransferRecord(Constant.REFRESHFLAG.REFRESHFLAGSAMEDAY);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        } finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }


    /**
     * @throws
     * @Description: 服务商转库报表查询
     * @author ljs
     * @date 2022/5/18
     */
    @ApiOperation(value = "服务商转库报表查询", notes = "服务商转库报表查询", produces = "application/json")
    @PostMapping(value = "/traceSpTransferRecordPage")
    public ResponseResult TraceSpTransferRecordPage(@RequestBody TraceSpTransferRecordPageDto traceSpTransferRecordPageDto) {
        try {
            return traceSpTransferRecordService.TraceSpTransferRecordPage(traceSpTransferRecordPageDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 服务商转库报表查询导出
     * @author ljs
     * @date 2022/5/18
     */
    @ApiOperation(value = "服务商转库报表查询导出", notes = "服务商转库报表查询导出", produces = "application/json")
    @PostMapping(value = "/downloadTraceSpTransferRecord")
    public void DownloadTraceSpTransferRecord(@RequestBody TraceSpTransferRecordPageDto traceSpTransferRecordPageDto) {
        try {
            traceSpTransferRecordService.downloadTraceSpTransferRecord(traceSpTransferRecordPageDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * @throws
     * @Description: 服务商转库报表模板下载
     * @author ljs
     * @date 2022/5/18
     */
    @ApiOperation(value = "服务商转库报表模板下载", notes = "服务商转库报表模板下载", produces = "application/json")
    @PostMapping(value = "/downloadTraceSpTransferRecordTemplate")
    public void downloadTraceSpTransferRecordTemplate() {
        try {
            traceSpTransferRecordService.downloadTraceSpTransferRecordTemplate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * @throws
     * @Description: 服务商转库报表模板导入
     * @author ljs
     * @date 2022/5/19
     */
    @ApiOperation(value = "服务商转库报表模板导入", notes = "服务商转库报表模板导入", produces = "application/json")
    @PostMapping(value = "/importTraceSpTransferRecordTemplate")
    public ResponseResult ImportTraceSpTransferRecordTemplate(@RequestParam("file") MultipartFile multipartFile) {
        try {
           return traceSpTransferRecordService.ImportTraceSpTransferRecordTemplate(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
}
