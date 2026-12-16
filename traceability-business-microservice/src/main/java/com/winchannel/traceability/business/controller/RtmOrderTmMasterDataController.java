package com.winchannel.traceability.business.controller;


import com.winchannel.traceability.business.service.IRtmOrderTmMasterDataService;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.PcWaitingCancelOrderDto;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectScanNoOutAndCanceledRtmOrderDTO;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectCustomerGpsInfoDto;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectWaitingCancelRtmOrderTmRequestDTO;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  pc端天猫待取消订单相关信息（此功能暂时不上线）
 * </p>
 *
 * @author dyq
 * @since 2022-10-24
 */
@RestController
@RequestMapping("/api/traceability/qrCode/rtmOrderTmMasterData")
@Api(value = "pc端天猫订单待取消报表相关操作")
public class RtmOrderTmMasterDataController {
    private static final Logger log = LoggerFactory.getLogger(RtmOrderTmMasterDataController.class);

    @Autowired
    private IRtmOrderTmMasterDataService iRtmOrderTmMasterDataService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 后台待取消订单集合信息
     * @param selectWaitingCancelRtmOrderTmRequestDTO
     * @return
     */
    @PostMapping(value = "/selectWaitingCancelRtmOrderMasterDataList")
    @ApiOperation(value = "待取消订单报表信息列表", notes = "待取消订单报表信息列表", produces = "application/json")
    public ResponseResult selectWaitingCancelRtmOrderMasterDataList(@RequestBody SelectWaitingCancelRtmOrderTmRequestDTO selectWaitingCancelRtmOrderTmRequestDTO) {
        return iRtmOrderTmMasterDataService.selectWaitingCancelRtmOrderTmMasterDataList(selectWaitingCancelRtmOrderTmRequestDTO);
    }
    /**
     * 已扫码未出库且已取消订单报表信息列表
     * @param dto
     * @return
     */
    @PostMapping(value = "/selectScanNoOutAndCanceledRtmOrderList")
    @ApiOperation(value = "已扫码未出库且已取消订单报表信息列表", produces = "application/json")
    public ResponseResult selectScanNoOutAndCanceledRtmOrderList(@RequestBody SelectScanNoOutAndCanceledRtmOrderDTO dto) {
        return iRtmOrderTmMasterDataService.selectScanNoOutAndCanceledRtmOrderList(dto);
    }


    @ApiOperation(value="pc端待取消天猫订单的取消订单(整单)", notes="pc端待取消天猫订单的取消订单（按钮为：取消)",produces = "application/json")
    @PostMapping(value = "/waitingCancelTmOrderToCancel")
    public ResponseResult waitingCancelTmOrderToCancel(@Validated @RequestBody PcWaitingCancelOrderDto pcWaitingCancelOrderDto){
        long startTime = System.currentTimeMillis();
        String lockkey = "waitingCancelTmOrderToCancel:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();//后台操作以订单号加锁为方式
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            ResponseResult responseResult = iRtmOrderTmMasterDataService.waitingCancelTmOrderToCancel(pcWaitingCancelOrderDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }


    @ApiOperation(value="获取服务商仓库信息")
    @PostMapping(value = "/selectCustomerGpsInfo")
    public ResponseResult selectCustomerGpsInfo(@Validated @RequestBody SelectCustomerGpsInfoDto selectCustomerGpsInfoDto){
        return iRtmOrderTmMasterDataService.selectCustomerGpsInfo(selectCustomerGpsInfoDto);
    }

}
