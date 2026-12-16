package com.winchannel.traceability.business.controller;


import com.winchannel.traceability.business.service.IDnScanDataService;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.BaseParamsDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author dyq
 * @since 2023-02-18
 */
@RestController
@RequestMapping("/api/traceability/dnScanData")
@Api(tags = "仓库获取本数据库发货单信息" ,value = "仓库获取本数据库发货单信息")
@Slf4j
public class DnScanDataController {

    @Resource
    private IDnScanDataService iDnScanDataService;
    @Resource
    StringRedisTemplate stringRedisTemplate;
    /**
     *@description  仓库获取未完成的发货单信息
     *@params
     *@return  
     *@author dyq
     *@date  2023/2/18
     */
    @PostMapping(value = "/getUncompletedSapDnCodeList")
    @ApiOperation(value = "仓库获取未完成的发货单信息", notes = "仓库获取未完成的发货单信息", produces = "application/json")
    public ResponseResult getUncompletedSapDnCodeList( @RequestBody BaseParamsDto baseParamsDto) {
        String lockkey = "schedule_getUncompletedSapDnCodeList:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "数据查询中，请稍后再查");
            }
            return iDnScanDataService.getUncompletedSapDnCodeList(baseParamsDto);
        } catch (Exception e) {
            log.error("getUncompletedSapDnCodeList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

}
