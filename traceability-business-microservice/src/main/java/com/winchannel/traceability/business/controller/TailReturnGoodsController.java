package com.winchannel.traceability.business.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.service.TailReturnGoodsService;
import com.winchannel.traceability.business.util.JsonUtil;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.checkinandout.dto.AfterSaleScanDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSelectBindingDto;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.vo.GetWholeOrderReturnDetailsVo;
import com.winchannel.traceability.commons.domain.traceability.vo.TailListVo;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @author renlf
 * @Description
 * @Date 2022/5/24
 **/
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/tailReturnGoods")
@Api(tags = "长尾退货操作")
public class TailReturnGoodsController {

    @Autowired
    TailReturnGoodsService tailReturnGoodsService;

    @Autowired
    StringRedisTemplate stringRedisTemplate;



    @PostMapping(value = "/getWholeOrderReturnList")
    @ApiOperation(value = "整单退货列表", notes = "整单退货列表", produces = "application/json")
    public ResponseResult<List<TailListVo>> getWholeOrderReturnList(@Validated @RequestBody TailReturnForm form) {
        try {
            return ResponseResult.seccess(tailReturnGoodsService.getWholeOrderReturnList(form));
        } catch (JsonProcessingException e) {
            log.error("getWholeOrderReturnList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/getWholeOrderReturnDetails")
    @ApiOperation(value = "整单退货详情", notes = "整单退货详情", produces = "application/json")
    public ResponseResult<GetWholeOrderReturnDetailsVo> getWholeOrderReturnDetails(@RequestBody @Validated(TailReturnForm.Detail.class) TailReturnForm form) {
        return ResponseResult.seccess(tailReturnGoodsService.getWholeOrderReturnDetails(form));
    }


    @ApiOperation(value="长尾服务商取消订单(整单)", notes="长尾服务商取消订单(整单)",produces = "application/json")
    @PostMapping(value = "/tailCancellationOfOrder")
    public ResponseResult tailCancellationOfOrder(@Validated @RequestBody GetSpCancellationOfOrderDto getSpCancellationOfOrderDto){
        long startTime = System.currentTimeMillis();
        String lockkey = "schedule_special_order_tail_cancellation_of_order:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            log.info("TailReturnGoodsController-tailCancellationOfOrder start ： " + getSpCancellationOfOrderDto);
            ResponseResult responseResult = tailReturnGoodsService.tailCancellationOfOrder(getSpCancellationOfOrderDto);
            log.info("TailReturnGoodsController-tailCancellationOfOrder end ： " + (System.currentTimeMillis() - startTime) + " ms");
            return responseResult;
        } catch (Exception e) {
            log.error("tailCancellationOfOrder error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }



    @PostMapping(value = "/getSingleOrderReturnList")
    @ApiOperation(value = "逐条退货列表", notes = "逐条退货列表", produces = "application/json")
    public ResponseResult<List<TailListVo>> getSingleOrderReturnList(@Validated @RequestBody TailReturnForm form) {
        try{
            return ResponseResult.seccess(tailReturnGoodsService.getSingleOrderReturnList(form));
        } catch (Exception e) {
            log.error("getSingleOrderReturnList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/singleScan")
    @ApiOperation(value = "逐条扫描", notes = "逐条扫描", produces = "application/json")
    public ResponseResult singleScan(@Validated @RequestBody GetSelectBindingDto getSelectBindingDto) {
        try {
            log.info("TraceMdmQrCodeController-cancelOrderQueryQrOrBr 请求:"+getSelectBindingDto);
            //return tailReturnGoodsService.singleScan(getSelectBindingDto);
            return tailReturnGoodsService.singleScanNew(getSelectBindingDto);
        } catch (Exception e) {
            log.error("singleScan error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/singleDetails")
    @ApiOperation(value = "逐条详情", notes = "逐条详情", produces = "application/json")
    public ResponseResult<List<TailListVo>> singleDetails(@Validated({TailReturnForm.Detail.class}) @RequestBody TailReturnForm form) {
        return ResponseResult.seccess(tailReturnGoodsService.singleDetails(form));
    }


    @ApiOperation(value="长尾取消订单(单条)", notes="长尾取消订单(单条)",produces = "application/json")
    @PostMapping(value = "/tailCancellationOfOrderSingle")
    public ResponseResult tailCancellationOfOrderSingle(@Validated @RequestBody GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto){
        long startTime = System.currentTimeMillis();
        String lockkey = "schedule_special_order_tail_cancellation_of_orderSingle:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            log.info("TailReturnGoodsController-tailCancellationOfOrderSingle start ： " + getSpCancellationOfOrderSingleDto);
            ResponseResult responseResult = this.tailReturnGoodsService.tailCancellationOfOrderSingle(getSpCancellationOfOrderSingleDto);
            log.info("TailReturnGoodsController-tailCancellationOfOrderSingle end ： " + (System.currentTimeMillis() - startTime) + " ms");
            return responseResult;
        } catch (Exception e) {
            log.error("tailCancellationOfOrderSingle error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    @ApiOperation(value="长尾退货失败(逐条)", notes="长尾退货失败(逐条)",produces = "application/json")
    @PostMapping(value = "/tailCancelToFail")
    public ResponseResult<Boolean> tailCancelToFail(@Validated @RequestBody TailReturnForm form){
        long startTime = System.currentTimeMillis();
        String lockkey = "schedule_special_order_tail_cancelTo_fail:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            log.info("TailReturnGoodsController-tailCancelToFail start ： " + form);
            Boolean aBoolean = this.tailReturnGoodsService.tailCancelToFail(form);
            log.info("TailReturnGoodsController-tailCancelToFail end ： " + (System.currentTimeMillis() - startTime) + " ms");
            return ResponseResult.seccess(aBoolean);
        } catch (Exception e) {
            log.error("tailCancelToFail error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    // ---------------------------------------------------------华丽分割线----------------------------------------------------
    @ApiOperation(value="pc端待取消订单的取消订单(整单)", notes="pc端待取消订单的取消订单整单（按钮为：取消成功)",produces = "application/json")
    @PostMapping(value = "/waitingCancelOrderToCancelSuccess")
    public ResponseResult waitingCancelOrderToCancelSuccess(@Validated @RequestBody PcWaitingCancelOrderDto pcWaitingCancelOrderDto){
        long startTime = System.currentTimeMillis();
        String lockkey = "waitingCancelOrderToCancelSuccess:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();//后台操作以订单号加锁为方式
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            log.info("waitingCancelOrderToCancelSuccess start ： " + pcWaitingCancelOrderDto);
            ResponseResult responseResult = tailReturnGoodsService.waitingCancelOrderToCancelSuccess(pcWaitingCancelOrderDto);
            log.info("waitingCancelOrderToCancelSuccess end ： " + (System.currentTimeMillis() - startTime) + " ms");
            return responseResult;
        } catch (Exception e) {
            log.error("waitingCancelOrderToCancelSuccess error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    @ApiOperation(value="pc端待取消订单退货失败", notes="pc端待取消订单退货失败（按钮为：取消失败)",produces = "application/json")
    @PostMapping(value = "/waitingCancelOrderToCancelFail")
    public ResponseResult<Boolean> waitingCancelOrderToCancelFail(@Validated @RequestBody TailReturnForm form){
        long startTime = System.currentTimeMillis();
        String lockkey = "waitingCancelOrderToCancelFail:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            log.info("waitingCancelOrderToCancelFail start ： " + form);
            Boolean aBoolean = this.tailReturnGoodsService.waitingCancelOrderToCancelFail(form);
            log.info("waitingCancelOrderToCancelFail end ： " + (System.currentTimeMillis() - startTime) + " ms");
            return ResponseResult.seccess(aBoolean);
        } catch (Exception e) {
            log.error("waitingCancelOrderToCancelFail error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }
    // ---------------------------------------------------------华丽分割线----------------------------------------------------


    @PostMapping(value = "/afterSaleSingleScan")
    @ApiOperation(value = "售后退货逐条扫描", notes = "售后退货逐条扫描", produces = "application/json")
    public ResponseResult afterSaleSingleScan(@Validated @RequestBody AfterSaleScanDto afterSaleScanDto) {
        log.info("==####售后退货逐条扫描TraceMdmQrCodeController-afterSaleSingleScan 请求入参:{}", JsonUtil.toJSONString(afterSaleScanDto));
        try {
            return tailReturnGoodsService.afterSaleSingleScan(afterSaleScanDto);
        } catch (Exception e) {
            log.error("==####afterSaleSingleScan error:{},{}",e.getMessage(),e);
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/getAfterSaleSingleScanList")
    @ApiOperation(value = "退货列表查询", notes = "退货列表查询", produces = "application/json")
    public ResponseResult getAfterSaleSingleScanList(@RequestBody AfterSaleReturnDto afterSaleReturnDto) {
        log.info("==####退货列表查询TraceMdmQrCodeController-getAfterSaleSingleScanList 请求入参:{}", JsonUtil.toJSONString(afterSaleReturnDto));
        try {
            return tailReturnGoodsService.getAfterSaleSingleScanList(afterSaleReturnDto);
        } catch (Exception e) {
            log.error("==####getAfterSaleSingleScanList error:{},{}",e.getMessage(),e);
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @ApiOperation(value="仓库售后批量退货", notes="仓库售后批量退货",produces = "application/json")
    @PostMapping(value = "/cdcAfterSaleBatchOrderReturn")
    public ResponseResult cdcAfterSaleBatchOrderReturn(@Validated @RequestBody CdcAfterSaleBatchOrderReturnDto cdcAfterSaleBatchOrderReturnDto){
        log.info("==####仓库售后批量退货-cdcAfterSaleBatchOrderReturn，请求入参:{}", JsonUtil.toJSONString(cdcAfterSaleBatchOrderReturnDto));
        long startTime = System.currentTimeMillis();
        String lockkey = "schedule_special_order_cdcAfterSaleBatchOrderReturn:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            ResponseResult responseResult = this.tailReturnGoodsService.cdcAfterSaleBatchOrderReturn(cdcAfterSaleBatchOrderReturnDto);
            log.info("TailReturnGoodsController-tailCancellationOfOrderSingle end ： " + (System.currentTimeMillis() - startTime) + " ms");
            return responseResult;
        } catch (Exception e) {
            log.error("cdcAfterSaleBatchOrderReturn error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    @ApiOperation(value="删除售后退货扫码缓存", notes="删除售后退货扫码缓存",produces = "application/json")
    @PostMapping(value = "/deleteCdcAfterSaleScanInfo")
    public ResponseResult deleteCdcAfterSaleScanInfo(@RequestBody AfterSaleDeleteDto afterSaleDeleteDto){
        log.info("==####删除售后退货扫码缓存-deleteCdcAfterSaleScanInfo，请求入参:{}", afterSaleDeleteDto);
        if(afterSaleDeleteDto == null){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2005);
        }
        try{
            return this.tailReturnGoodsService.deleteCdcAfterSaleScanInfo(afterSaleDeleteDto.getTransId());
        } catch (Exception e) {
            log.error("deleteCdcAfterSaleScanInfo error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

}
