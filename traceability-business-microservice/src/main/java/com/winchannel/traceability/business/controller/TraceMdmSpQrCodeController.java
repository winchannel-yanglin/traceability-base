package com.winchannel.traceability.business.controller;


import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CheckInAndOutAppDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CheckInAndOutDto;
import com.winchannel.traceability.commons.domain.traceability.dto.GetDnCodeListDto;
import com.winchannel.traceability.commons.domain.traceability.dto.GetSapCustnoListDto;
import com.winchannel.traceability.commons.domain.traceability.dto.RetailerDto;
import com.winchannel.traceability.commons.domain.traceability.dto.ScanDataDto;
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

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@RestController
@Slf4j
@RequestMapping(value = "/app/traceability/spQrCode")
@Api(tags = "app操作")
public class TraceMdmSpQrCodeController {
    @Autowired
    TraceMdmQrCodeService iTraceMdmQrCodeService;

    @Autowired
    CheckInAndOutService checkInAndOutService;

    @Autowired
    RetailerService retailerService;

    @Autowired
    TraceTransService iTraceTransService;

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @Autowired
    TraceRtmOrderTimeRecordService  traceRtmOrderTimeRecordService;


    /**
     * @throws
     * @Description: 经销商出库二维码校验
     * @author ljs
     * @date 2021/5/14
     */
    @ApiOperation(value = "经销商出库二维码校验", notes = "经销商出库二维码校验", produces = "application/json")
    @PostMapping(value = "/getCheckInAndOut")
    public ResponseResult getCheckInAndOut(@Validated @RequestBody CheckInAndOutAppDto checkInAndOutApp) {
        try {
            log.info("TraceMdmSpQrCodeController-getCheckInAndOut-请求: " + checkInAndOutApp);
            if(Objects.isNull(checkInAndOutApp.getQrCode())||checkInAndOutApp.getQrCode().isEmpty()){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2044);
            }
            CheckInAndOutDto checkInAndOut  = new CheckInAndOutDto();
            checkInAndOut.setQrCode(checkInAndOutApp.getQrCode().get(0));
            return checkInAndOutService.getCheckInAndOut(checkInAndOut, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES,Constant.TRANSTYPE.OUT);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("getCheckInAndOut app error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }



//    /**
//     * @throws
//     * @Description: 经销商入库
//     * @author ljs
//     * @date 2021/5/27
//     */
//    @PostMapping(value = "/spCreateInTrans")
//    @ApiOperation(value = "经销商入库", notes = "经销商入库", produces = "application/json")
//    public ResponseResult SpCreateIn(@Validated @RequestBody SpCreateInTransDto spCreateInTransDto) {
//
//        try {
//            return iTraceMdmQrCodeService.spCreateIn(spCreateInTransDto,Constant.LOCATION.LOCATION_NO);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseResult.error();
//        }
//
//    }
//
//    /**
//     * @throws
//     * @Description: 经销商出库
//     * @author ljs
//     * @date 2021/5/27
//     */
//    @PostMapping(value = "/spCreateOutTrans")
//    @ApiOperation(value = "经销商出库", notes = "经销商出库", produces = "application/json")
//    public ResponseResult SpCreateOut(@Validated @RequestBody SpCreateOutTransDto spCreateOutTransDto) {
//        try {
//            return iTraceMdmQrCodeService.spCreateOut(spCreateOutTransDto,Constant.LOCATION.LOCATION_NO);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseResult.error();
//        }
//    }


    /**
     * @throws
     * @Description: 根据货单号获取列表
     * @author ljs
     * @date 2021/6/9
     */
    @PostMapping(value = "/getDnCodeList")
    @ApiOperation(value = "根据货单号获取列表", notes = "根据货单号获取列表", produces = "application/json")
    public ResponseResult getDnCodeList(@Validated @RequestBody GetDnCodeListDto getDnCodeListDto) {
        try {
            return iTraceMdmQrCodeService.getDnCodeList(getDnCodeListDto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("getDnCodeList app error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * @throws
     * @Description: 查询SP/CDC出入库记录
     * @author ljs
     * @date 2021/6/21
     */
    @ApiOperation(value = "查询SP/CDC出入库记录", notes = "查询SP/CDC出入库记录", produces = "application/json")
    @PostMapping(value = "/getInAndOutRecordList")
    public ResponseResult getInAndOutRecordList(@Validated @RequestBody GetSapCustnoListDto getSapCustnoListDto) {
        try {
            return new ResponseResult(iTraceTransService.getInAndOutRecordList(getSapCustnoListDto));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("getInAndOutRecordList app error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    // ------------------------------------分割线下面是门店接口-----------------------------------------------------




    @ApiOperation(value="门店收货、发货接口", notes="门店收货、发货接口",produces = "application/json")
    @PostMapping(value = "/retaliterReceiptAndShipp1")
    public ResponseResult retaliterReceiptAndShipp(@RequestBody RetailerDto retailerDto){
        try {
            return retailerService.retaliterReceiptAndShipp(retailerDto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("retaliterReceiptAndShipp1 app error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }



    @ApiOperation(value="查询订单下每个SKU扫描数量", notes="查询订单下每个SKU扫描数量",produces = "application/json")
    @PostMapping(value = "/queryOrderScanData")
    public ResponseResult queryOrderScanData(@RequestBody ScanDataDto scanDataDto){
        try {
            return retailerService.queryOrderScanData(scanDataDto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("queryOrderScanData app error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    @ApiOperation(value="检验qrCode真伪", notes="检验qrCode真伪",produces = "application/json")
    @PostMapping(value = "/checkQrCodeAndRetSkuData")
    public ResponseResult checkQrCodeAndRetSkuData(@RequestBody RetailerDto retailerDto){
        try {
            return retailerService.checkQrCodeAndRetSkuData(retailerDto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("checkQrCodeAndRetSkuData app error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @ApiOperation(value="门店新确认收货接口", notes="门店新确认收货接口",produces = "application/json")
    @PostMapping(value = "/retaliterReceipt")
    public ResponseResult retaliterReceipt(@RequestBody RetailerDto retailerDto){
        try {
            log.info("门店新确认收货接口请求: " + retailerDto);
            return retailerService.retaliterReceipt(retailerDto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("retaliterReceipt app error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }
    @ApiOperation(value="门店新确认出库接口", notes="门店新确认出库接口",produces = "application/json")
    @PostMapping(value = "/retaliterReceiptAndShipp")
    public ResponseResult deliveryReceipt(@RequestBody RetailerDto retailerDto){
        String lockkey = "schedule:saveProdectData";
        String value = UUID.randomUUID().toString();
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 5, TimeUnit.MINUTES)){
                return ResponseResult.seccess("系统保存中，请勿重复操作！");
            }
            log.info("门店新确认出库接口: " + retailerDto);
            return retailerService.deliveryReceipt(retailerDto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("门店新确认出库接口 错误：{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

}
