package com.winchannel.traceability.business.controller;

import com.winchannel.traceability.business.service.SpecialOrderQrCodeService;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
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
 * 长尾订单扫码枪操作（cdc角色）
 *
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/specialOrderQrCode")
@Api(tags = "特殊类型订单扫码枪操作")
public class SpecialOrderQrCodeController {
    @Autowired
    SpecialOrderQrCodeService specialOrderQrCodeService;

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    /**
     * @throws
     * @Description: 获取货单号列表
     * @author ljs
     * @date 2022/5/23
     */
    @PostMapping(value = "/getSpecialOrderDnCodeList")
    @ApiOperation(value = "获取货单号列表", notes = "获取货单号列表", produces = "application/json")
    public ResponseResult getSpecialOrderDnCodeList(@Validated @RequestBody GetDnCodeListDto getDnCodeListDto) {
        try {
            //return specialOrderQrCodeService.getSpecialOrderDnCodeList(getDnCodeListDto);
            return specialOrderQrCodeService.getSpecialOrderDnCodeListNew(getDnCodeListDto);
        } catch (Exception e) {
            log.error("getSpecialOrderDnCodeList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }



    /**
     * @throws
     * @Description: 特殊类型订单仓库绑定加出库
     * @author ljs
     * @date 2022/5/23
     */
    @PostMapping(value = "/getSpecialOrderBindingQrCode")
    @ApiOperation(value = "特殊类型订单仓库绑定加出库", notes = "特殊类型订单仓库绑定加出库", produces = "application/json")
    public ResponseResult getSpecialOrderBindingQrCode(@Validated @RequestBody GetBindingQrCodeDto getBindingTransDto) {
        long startTime = System.currentTimeMillis();
        String lockkey = "schedule_special_order_binding:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            log.info("SpecialOrderQrCodeController-getSpecialOrderBindingQrCode 请求 ： " + getBindingTransDto);
            //ResponseResult cdcBindingTrans = specialOrderQrCodeService.getSpecialOrderCdcBindingTrans(getBindingTransDto,Constant.USER_TYPE.USER_CDC);
            ResponseResult cdcBindingTrans = specialOrderQrCodeService.getSpecialOrderCdcBindingTransNew(getBindingTransDto,Constant.USER_TYPE.USER_CDC);
            log.info("================= 特殊类型订单仓库绑定加出库:getSpecialOrderBindingQrCode  :" + (System.currentTimeMillis() - startTime) + " ms");
            return cdcBindingTrans;

        } catch (Exception e) {
            log.error("getSpecialOrderBindingQrCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }




    /**
     * @throws
     * @Description: 查询订单信息主表
     * @author ljs
     * @date 2022/5/25
     */
    @PostMapping(value = "/selectRtmOrderMasterDataList")
    @ApiOperation(value = "查询订单信息主表", notes = "查询订单信息主表", produces = "application/json")
    public ResponseResult selectRtmOrderMasterDataList(@RequestBody SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) {
        try {
            return specialOrderQrCodeService.selectRtmOrderMasterDataList(selectRtmOrderMasterDataList);
        } catch (Exception e) {
            log.error("selectRtmOrderMasterDataList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }



    /**
     * @throws
     * @Description: 查询订单信息主表
     * @author ljs
     * @date 2022/5/25
     */
    @PostMapping(value = "/selectRtmOrderMasterDataOne")
    @ApiOperation(value = "查询订单信息主表详细", notes = "查询订单信息主表详细", produces = "application/json")
    public ResponseResult selectRtmOrderMasterDataOne(@RequestBody SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) {
        try {
            return specialOrderQrCodeService.selectRtmOrderMasterDataOne(selectRtmOrderMasterDataList);
        } catch (Exception e) {
            log.error("selectRtmOrderMasterDataOne error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 订单信息主表导出
     * @author ljs
     * @date 2022/5/25
     */
    @ApiOperation(value = "订单信息主表导出", notes = "订单信息主表导出", produces = "application/json")
    @PostMapping(value = "/downloadRtmOrderMasterData")
    public void downloadRtmOrderMasterData(@RequestBody SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) {
        try {
            specialOrderQrCodeService.downloadRtmOrderMasterData(selectRtmOrderMasterDataList);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("selectRtmOrderMasterDataOne error:{},{}",e.getMessage(),e);
        }
    }


    /**
     * @throws
     * @Description: 长尾订单PC端出库按钮
     * @author ljs
     * @date 2022/5/25
     */
    @ApiOperation(value = "长尾订单PC端出库按钮", notes = "长尾订单PC端出库按钮", produces = "application/json")
    @PostMapping(value = "/updateRtmOrderMasterData")
    public ResponseResult updateRtmOrderMasterData(@RequestBody SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) {
        long startTime = System.currentTimeMillis();
        String lockkey = "schedule_update_rtmOrder_master_data:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            log.info("SpecialOrderQrCodeController-updateRtmOrderMasterData 请求 ： " + selectRtmOrderMasterDataList);
            ResponseResult responseResult = specialOrderQrCodeService.updateRtmOrderMasterData(selectRtmOrderMasterDataList);
            log.info("================= 长尾订单PC端出库按钮:updateRtmOrderMasterData  :" + (System.currentTimeMillis() - startTime) + " ms");
            return responseResult;

        } catch (Exception e) {
            log.error("updateRtmOrderMasterData error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     * 后台待取消订单集合信息
     * 广州RDC角色-既是 长尾出仓信息
     * @param selectWaitingCancelRtmOrderRequestDTO
     * @return
     */
    @PostMapping(value = "/selectWaitingCancelRtmOrderMasterDataList")
    @ApiOperation(value = "待取消订单报表信息列表", notes = "待取消订单报表信息列表", produces = "application/json")
    public ResponseResult selectWaitingCancelRtmOrderMasterDataList(@RequestBody SelectWaitingCancelRtmOrderRequestDTO selectWaitingCancelRtmOrderRequestDTO) {
        try {
            return specialOrderQrCodeService.selectWaitingCancelRtmOrderMasterDataList(selectWaitingCancelRtmOrderRequestDTO);
        } catch (Exception e) {
            log.error("selectWaitingCancelRtmOrderMasterDataList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    @PostMapping(value = "/downloadWaitingCancelRtmOrder")
    @ApiOperation(value = "长尾后待取消订单数据统计导出", notes = "长尾后待取消订单数据统计导出", produces = "application/json")
    public void downloadLongTailDataStatistics(@Validated @RequestBody SelectWaitingCancelRtmOrderRequestDTO dataStatisticsDto) {
        try {
            specialOrderQrCodeService.downloadLongTailDataStatistics(dataStatisticsDto);
        } catch (Exception e) {
            log.error("downloadWaitingCancelRtmOrder error:{},{}",e.getMessage(),e);
        }
    }

}
