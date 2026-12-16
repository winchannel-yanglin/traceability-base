package com.winchannel.traceability.business.controller;

import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CancelOrderBaseDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CheckInAndOutDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSelectBindingDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSkuDto;
import com.winchannel.traceability.commons.domain.checkinandout.vo.CheckInAndOutVo;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.vo.GetOrderNumberListVo;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.JsonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/qrCode")
@Api(tags = "扫码枪操作",value = "服务商出入库、校验、cdc入库、校验、服务商退单、缓存等操作")
public class TraceMdmQrCodeController {
    @Autowired
    TraceMdmQrCodeService iTraceMdmQrCodeService;
    @Autowired
    CheckInAndOutService checkInAndOutService;
    @Autowired
    TraceTransService iTraceTransService;
    @Autowired
    UserInfoService userInfoService;

    @Autowired
    TransDataStatisticsService transDataStatisticsService;

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @Autowired
    TraceMdmOperationRecordService traceMdmOperationRecordService;

    @Resource
    private TraceTransService traceTransService;
    /**
     * @throws
     * @Description: 经销商出库二维码校验
     * @author ljs
     * @date 2021/5/14
     */
    @ApiOperation(value = "经销商出库二维码校验", notes = "经销商出库二维码校验", produces = "application/json")
    @PostMapping(value = "/getCheckInAndOut")
    public ResponseResult getCheckInAndOut(@Validated @RequestBody CheckInAndOutDto checkInAndOut) {
        long startTime = System.currentTimeMillis();
        try {
            log.info("==####经销商出库二维码校验-请求入参，checkInAndOut:{}", JsonUtil.toJSONString(checkInAndOut));
            //ResponseResult checkInAndOut1 = checkInAndOutService.getCheckInAndOut(checkInAndOut, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES, Constant.TRANSTYPE.OUT);
            ResponseResult checkInAndOut1 = checkInAndOutService.getCheckInAndOutNew(checkInAndOut, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES, Constant.TRANSTYPE.OUT);
            log.info("=================TraceMdmQrCodeController-getCheckInAndOut end Total " + (System.currentTimeMillis() - startTime) + " ms");
            //return checkInAndOut1;
            // 保存缓存信息
            if(StringUtils.isNotBlank(checkInAndOut.getSpCacheType())){
                if(Objects.equals("1",checkInAndOut.getSpCacheType())){
                    // 出库缓存
                    return getCacheResponseResult(3,null,checkInAndOut, checkInAndOut1);
                }else if(Objects.equals("2",checkInAndOut.getSpCacheType())){
                     // 转库缓存
                    return getCacheResponseResult(4,null,checkInAndOut, checkInAndOut1);
                }else{
                    return ResponseResult.error("spCacheType类型错误，仅支持（1：经销商出库，2：经销商转库）");
                }
            }else{
                return checkInAndOut1;
            }

        } catch (Exception e) {
            log.error("getCheckInAndOut error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * @throws
     * @Description: 经销商出库条形码校验(由于需要查询全量二维码信息因此这里不做变动，正常情况也不会产生错误信息<>2022.08.30</>)
     * @author ljs
     * @date 2021/8/25
     */
    @ApiOperation(value = "经销商出库条形码校验", notes = "经销商出库条形码校验", produces = "application/json")
    @PostMapping(value = "/getCheckInAndOutByBrCode")
    public ResponseResult getCheckInAndOutByBrCode(@Validated @RequestBody CheckInAndOutDto checkInAndOut) {
        long startTime = System.currentTimeMillis();
        try {
            log.info("==####经销商出库条形码校验-请求入参，checkInAndOut:{}", JsonUtil.toJSONString(checkInAndOut));
            //ResponseResult checkInAndOutByBrCode = iTraceMdmQrCodeService.getCheckInAndOutByBrCode(checkInAndOut);
            ResponseResult checkInAndOutByBrCode = iTraceMdmQrCodeService.getCheckInAndOutByBrCodeNew(checkInAndOut);
            log.info("=================TraceMdmQrCodeController-getCheckInAndOutByBrCode end Total " + (System.currentTimeMillis() - startTime) + " ms");
            //return checkInAndOutByBrCode;
             // 保存缓存信息
            if(StringUtils.isNotBlank(checkInAndOut.getSpCacheType())){
                if(Objects.equals("1",checkInAndOut.getSpCacheType())){
                    // 出库缓存
                    return getCacheResponseResult(3,null,checkInAndOut, checkInAndOutByBrCode);
                }else if(Objects.equals("2",checkInAndOut.getSpCacheType())){
                    // 转库缓存
                    return getCacheResponseResult(4,null,checkInAndOut, checkInAndOutByBrCode);
                }else{
                    return ResponseResult.error("spCacheType类型错误，仅支持（1：经销商出库，2：经销商转库）");
                }
            }else{
                return checkInAndOutByBrCode;
            }
        } catch (Exception e) {
            log.error("getCheckInAndOutByBrCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * @throws
     * @Description: 仓库绑定加出库, 二维码/条形码校验
     * @author ljs
     * @date 2021/5/14
     */
    @ApiOperation(value = "仓库绑定加出库,二维码/条形码校验", notes = "仓库绑定,二维码/条形码校验", produces = "application/json")
    @PostMapping(value = "/getCdcCheckInAndOut")
    public ResponseResult getCdcCheckInAndOut(@Validated @RequestBody CheckInAndOutDto checkInAndOut) {
        try {
            log.info("TraceMdmQrCodeController-getCdcCheckInAndOut-请求: " + checkInAndOut);
            if (StringUtils.isBlank(checkInAndOut.getBarCode())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2029);
            }
            ResponseResult responseResult = checkInAndOutService.getCheckInAndOutForCDC(checkInAndOut, Constant.BARCODETYPE.YES, Constant.COMPLETEFLAG.COMPLETEFLAGNO, Constant.TRANSTYPE.BINDING, Constant.USER_TYPE.USER_CDC);
            // 保存到缓存中
            return getCacheResponseResult(1,null,checkInAndOut, responseResult);
        } catch (Exception e) {
            log.error("getCdcCheckInAndOut error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 经销商绑定, 二维码/条形码校验
     * @author ljs
     * @date 2021/5/14
     */
    @ApiOperation(value = "经销商绑定,二维码/条形码校验", notes = "经销商绑定,二维码/条形码校验", produces = "application/json")
    @PostMapping(value = "/getSpCheckInAndOut")
    public ResponseResult getSpCheckInAndOut(@Validated @RequestBody CheckInAndOutDto checkInAndOut) {
        try {
            log.info("TraceMdmQrCodeController-getSpCheckInAndOut-请求: " + checkInAndOut);
            if (StringUtils.isBlank(checkInAndOut.getBarCode())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2029);
            }
            return checkInAndOutService.getCheckInAndOut(checkInAndOut, Constant.BARCODETYPE.YES, Constant.COMPLETEFLAG.COMPLETEFLAGNO, Constant.TRANSTYPE.IN);
        } catch (Exception e) {
            log.error("getSpCheckInAndOut error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * @throws
     * @Description: 仓库绑定加出库
     * @author ljs
     * @date 2021/5/18
     */
    @PostMapping(value = "/getBindingQrCode")
    @ApiOperation(value = "仓库绑定加出库", notes = "仓库绑定加出库", produces = "application/json")
    public ResponseResult getBindingTrans(@Validated @RequestBody GetBindingQrCodeDto getBindingTransDto) {
        long startTime = System.currentTimeMillis();
        String lockkey = "schedule_get_binding_trans:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            log.info("TraceMdmQrCodeController-getBindingTrans 请求 ： " + getBindingTransDto);
            ResponseResult cdcBindingTrans = iTraceMdmQrCodeService.getCdcBindingTrans(getBindingTransDto, Constant.USER_TYPE.USER_CDC);
            log.info("================= 仓库绑定加出库:getBindingQrCode  :" + (System.currentTimeMillis() - startTime) + " ms");
            return cdcBindingTrans;

        } catch (Exception e) {
            log.error("getBindingQrCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }


//    /**
//     * @throws
//     * @Description: 仓库绑定加出库
//     * @author ljs
//     * @date 2021/5/18
//     */
//    @PostMapping(value = "/getBindingQrCode")
//    @ApiOperation(value = "仓库绑定加出库", notes = "仓库绑定加出库", produces = "application/json")
//    public ResponseResult getBindingTrans(@Validated @RequestBody GetBindingQrCodeDto getBindingTransDto) {
//        log.info("TraceMdmQrCodeController-getBindingTrans 请求 ： " + getBindingTransDto);
//        return iTraceMdmQrCodeService.getAsynchronousCdcBindingTrans(getBindingTransDto, Constant.USER_TYPE.USER_CDC);
//    }


    /**
     * @throws
     * @Description: 经销商绑定加入库
     * @author ljs
     * @date 2021/6/1
     */
    @PostMapping(value = "/getSpBindingQrCode")
    @ApiOperation(value = "经销商绑定", notes = "经销商绑定加入库", produces = "application/json")
    public ResponseResult getSpBindingQrCode(@Validated @RequestBody GetBindingQrCodeDto getBindingTransDto) {
        String lockkey = "schedule_get_sp_binding_qr_code:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            log.info("TraceMdmQrCodeController-getSpBindingQrCode 请求： " + getBindingTransDto);
            return iTraceMdmQrCodeService.getSpBindingTrans(getBindingTransDto, Constant.USER_TYPE.SUER_SP);
        } catch (Exception e) {
            log.error("getSpBindingQrCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }


    /**
     * @throws
     * @Description: 经销商替换
     * @author ljs
     * @date 2021/6/2
     */
    @PostMapping(value = "/getSpReplace")
    @ApiOperation(value = "经销商替换", notes = "经销商替换", produces = "application/json")
    public ResponseResult getSpReplace(@Validated @RequestBody GetSpReplaceDto getSpReplaceDto) {
        String lockkey = "schedule_get_sp_replace:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey,value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            return iTraceMdmQrCodeService.getSpReplace(getSpReplaceDto);
        } catch (Exception e) {
            log.error("getSpReplace error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     * @throws
     * @Description: 经销商入库
     * @author ljs
     * @date 2021/5/27
     */
    @PostMapping(value = "/spCreateInTrans")
    @ApiOperation(value = "经销商入库", notes = "经销商入库", produces = "application/json")
    public ResponseResult SpCreateIn(@Validated @RequestBody SpCreateInTransDto spCreateInTransDto) {
        long startTime = System.currentTimeMillis();
        String lockkey = "schedule_sp_create_in:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode()+spCreateInTransDto.getDnCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            if (Objects.isNull(spCreateInTransDto.getCustomerGpsId())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2045);
            }
            ResponseResult responseResult = iTraceMdmQrCodeService.spCreateIn(spCreateInTransDto, Constant.LOCATION.LOCATION_YES);
            log.info("=================TraceMdmQrCodeServiceImpl-SpCreateIn end Total " + (System.currentTimeMillis() - startTime) + " ms");
            return responseResult;
        } catch (Exception e) {
            log.error("spCreateInTrans error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     * @throws
     * @Description: 经销商出库
     * @author ljs
     * @date 2021/5/27
     */
    @PostMapping(value = "/spCreateOutTrans")
    @ApiOperation(value = "经销商出库", notes = "经销商出库", produces = "application/json")
    public ResponseResult SpCreateOut(@Validated @RequestBody SpCreateOutTransDto spCreateOutTransDto) {
        long startTime = System.currentTimeMillis();
        String lockkey = "schedule_sp_create_out:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode()+spCreateOutTransDto.getOrderNo();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            if (Objects.isNull(spCreateOutTransDto.getCustomerGpsId())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2045);
            }
            ResponseResult responseResult = iTraceMdmQrCodeService.spCreateOut(spCreateOutTransDto, Constant.LOCATION.LOCATION_YES);
            log.info("=================TraceMdmQrCodeServiceImpl-SpCreateOut end Total " + (System.currentTimeMillis() - startTime) + " ms");
            return responseResult;
        } catch (Exception e) {
            log.error("spCreateOutTrans error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }


    /**
     * @throws
     * @Description: 根据条形码返回sku信息
     * @author ljs
     * @date 2021/6/9
     */
    @ApiOperation(value = "根据条形码返回sku信息", notes = "根据条形码返回sku信息", produces = "application/json")
    @PostMapping(value = "/getSku")
    public ResponseResult getSku(@Validated @RequestBody GetSkuDto getSkuDto) {
        try {
            log.info("TraceMdmQrCodeController-getSku-请求: " + getSkuDto);
            return checkInAndOutService.getSku(getSkuDto);
        } catch (Exception e) {
            log.error("getSku error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 根据货单号获取列表
     * @author ljs
     * @date 2021/6/9
     */
    @PostMapping(value = "/getDnCodeList")
    @ApiOperation(value = "根据货单号获取列表", notes = "服务商入库根据货单号获取列表", produces = "application/json")
    public ResponseResult getDnCodeList(@Validated @RequestBody GetDnCodeListDto getDnCodeListDto) {
        try {
            return iTraceMdmQrCodeService.getDnCodeList(getDnCodeListDto);
        } catch (Exception e) {
            log.error("getDnCodeList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * @throws
     * @Description: 仓库根据货单号获取列表
     * @author ljs
     * @date 2021/6/9
     */
    @PostMapping(value = "/getSapDnCodeList")
    @ApiOperation(value = "仓库根据货单号获取列表", notes = "仓库根据货单号获取列表", produces = "application/json")
    public ResponseResult getSapDnCodeList(@Validated @RequestBody GetDnCodeListDto getDnCodeListDto) {
        try {
            return iTraceMdmQrCodeService.getSapDnCodeList(getDnCodeListDto);
        } catch (Exception e) {
            log.error("getSapDnCodeList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 查询SP/CDC出入库记录
     * @author ljs
     * @date 2021/6/21
     */
    @ApiOperation(value = "查询SP/CDC/REL 出入库记录", notes = "查询SP/CDC出入库记录", produces = "application/json")
    @PostMapping(value = "/getInAndOutRecordList")
    public ResponseResult getInAndOutRecordList(@Validated @RequestBody GetSapCustnoListDto getSapCustnoListDto) {
        try {
            return iTraceTransService.getInAndOutRecordList(getSapCustnoListDto);
        } catch (Exception e) {
            log.error("getInAndOutRecordList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 后台数据统计
     * @author ljs
     * @date 2021/5/25
     */
    @PostMapping(value = "/getDataStatistics")
    @ApiOperation(value = "后台数据统计", notes = "后台数据统计", produces = "application/json")
    public ResponseResult getDataStatistics(@Validated @RequestBody DataStatisticsDto dataStatisticsDto) {
        try {
            return iTraceMdmQrCodeService.getDataStatistics(dataStatisticsDto,Constant.PAGETYPE.PAGETYPE_YES);
        } catch (Exception e) {
            log.error("getDataStatistics error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * 售后订单退货统计
     * @param afterSaleReturnOrderDto
     * @return
     */
    @PostMapping(value = "/queryAfterSaleReturnOrder")
    @ApiOperation(value = "售后订单退货统计", notes = "售后订单退货统计", produces = "application/json")
    public ResponseResult queryAfterSaleReturnOrder(@Validated @RequestBody AfterSaleReturnOrderDto afterSaleReturnOrderDto) {
        try {
            return iTraceMdmQrCodeService.queryAfterSaleReturnOrder(afterSaleReturnOrderDto,Constant.PAGETYPE.PAGETYPE_YES);
        } catch (Exception e) {
            log.error("getDataStatistics error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: 后台数据统计（仓库）
     * @author ljs
     * @date 2021/12/27
     */
    @PostMapping(value = "/getCdcDataStatistics")
    @ApiOperation(value = "后台数据统计（仓库）", notes = "后台数据统计（仓库）", produces = "application/json")
    public ResponseResult getCdcDataStatistics(@Validated @RequestBody CdcDataStatisticsDto cdcdataStatisticsDto) {
        try {
            return iTraceMdmQrCodeService.getCdcDataStatistics(cdcdataStatisticsDto,Constant.PAGETYPE.PAGETYPE_YES);
        } catch (Exception e) {
            log.error("getCdcDataStatistics error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: (2021.7.14需求变更)删除绑定记录
     * @author ljs
     * @date 2021/7/14
     */
    @PostMapping(value = "/delectTraceTrans")
    @ApiOperation(value = "删除绑定记录", notes = "删除绑定记录", produces = "application/json")
    public ResponseResult delectTraceTrans(@Validated @RequestBody GetDnCodeListDto getDnCodeListDto) {
        try {
            return iTraceTransService.delectTraceTrans(getDnCodeListDto.getDnCode());
        } catch (Exception e) {
            log.error("delectTraceTrans error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @throws
     * @Description: (2021.7.14需求变更)根据二维码查询主数据表绑定关系
     * @author ljs
     * @date 2021/7/14
     */
    @PostMapping(value = "/getSelectBindingByBrCode")
    @ApiOperation(value = "根据二维码/条形码查询主数据表绑定关系", notes = "根据二维码/条形码查询主数据表绑定关系", produces = "application/json")
    public ResponseResult getSelectBindingByQrCode(@Validated @RequestBody GetSelectBindingDto getSelectBindingDto) {
        try {
            if (StringUtils.isNotBlank(getSelectBindingDto.getQrCode())) {
                return iTraceMdmQrCodeService.getSelectBindingByQrCode(getSelectBindingDto.getQrCode());
            }
            //(2021.7.27需求变更)根据条形码查询主数据表绑定关系
            ResponseResult selectBindingByBrCode = iTraceMdmQrCodeService.getSelectBindingByBrCode(getSelectBindingDto.getBarCode());
            // 保存到缓存中
            return getCacheResponseResult(2,getSelectBindingDto,null, selectBindingByBrCode);
        } catch (Exception e) {
            log.error("getSelectBindingByQrCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 根据ParentCode获取经销商对应门店信息
     * @throws
     * @author ljs
     * @date 2021/8/2
     */
    @ApiOperation(value="根据ParentCode获取经销商对应门店信息", notes="根据ParentCode获取经销商对应门店信息",produces = "application/json")
    @PostMapping(value = "/getCustomerInfoByParentCode")
    public ResponseResult getCustomerInfoByParentCode(){
        try {
            log.info("TraceMdmQrCodeController-getCustomerInfoByParentCode");
            CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
            String userCustCode = infoBean.getCustCode();
            return userInfoService.getCustomerInfoByParentCode(userCustCode);
        } catch (Exception e) {
            log.error("getCustomerInfoByParentCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 根据CustCode调用B2B查询订单号
     * @throws
     * @author ljs
     * @date 2021/8/2
     */
    @ApiOperation(value="根据CustCode调用B2B查询订单号", notes="根据CustCode调用B2B查询订单号",produces = "application/json")
    @PostMapping(value = "/getRestTemplateByCustCode")
    public ResponseResult getRestTemplateByCustCode(@Validated @RequestBody GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto){
        try {
            log.info("TraceMdmQrCodeController-getRestTemplateByCustCode 请求:"+getRestTemplateByCustCodeDto);
            return iTraceTransService.getRestTemplateByCustCode(getRestTemplateByCustCodeDto);
        } catch (Exception e) {
            log.error("getRestTemplateByCustCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 根据CustCode调用B2B查询订单号打印列表(扫码枪)
     * @throws
     * @author ljs
     * @date 2022/3/9
     */
    @ApiOperation(value="根据CustCode调用B2B查询订单号打印列表", notes="根据CustCode调用B2B查询订单号打印列表",produces = "application/json")
    @PostMapping(value = "/getPrintList")
    public ResponseResult getPrintList(@Validated @RequestBody GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto){
        try {
            log.info("TraceMdmQrCodeController-getPrintList 请求:"+getRestTemplateByCustCodeDto);
            return iTraceTransService.getPrintList(getRestTemplateByCustCodeDto);
        } catch (Exception e) {
            log.error("getPrintList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 根据订单号调用B2B查询订单详情
     * @throws
     * @author ljs
     * @date 2021/8/2
     */
    @ApiOperation(value="根据订单号调用B2B查询订单详情", notes="根据订单号调用B2B查询订单详情",produces = "application/json")
    @PostMapping(value = "/getRestTemplateByOrderCode")
    public ResponseResult getRestTemplateByOrderCode(@Validated @RequestBody GetRestTemplateByOrderCodeDto getRestTemplateByOrderCodeDto){
        try {
            log.info("TraceMdmQrCodeController-getRestTemplateByOrderCode 请求:"+getRestTemplateByOrderCodeDto);
            return iTraceTransService.getRestTemplateByOrderCode(getRestTemplateByOrderCodeDto);
        } catch (Exception e) {
            log.error("getRestTemplateByOrderCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 服务商取消订单(整单)
     * @throws
     * @author ljs
     * @date 2021/11/11
     */
    @ApiOperation(value="服务商取消订单(整单)", notes="服务商取消订单(整单)",produces = "application/json")
    @PostMapping(value = "/getSpCancellationOfOrder")
    public ResponseResult getSpCancellationOfOrder(@Validated @RequestBody GetSpCancellationOfOrderDto getSpCancellationOfOrderDto){
        try {
            log.info("TraceMdmQrCodeController-getSpCancellationOfOrder 请求:"+getSpCancellationOfOrderDto);
            return iTraceMdmQrCodeService.getSpCancellationOfOrder(getSpCancellationOfOrderDto);
            //return iTraceMdmQrCodeService.getSpCancellationOfOrderNew(getSpCancellationOfOrderDto);
        } catch (Exception e) {
            log.error("getSpCancellationOfOrder error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 服务商取消订单根据条形码或二维码带出信息(单条)《弃用》
     * @throws
     * @author ljs
     * @date 2021/11/18
     */
    @ApiOperation(value="服务商取消订单根据条形码或二维码带出信息(单条)", notes="服务商取消订单根据条形码或二维码带出信息(单条)",produces = "application/json")
    @PostMapping(value = "/cancelOrderQueryQrOrBr")
    public ResponseResult cancelOrderQueryQrOrBr(@Validated @RequestBody GetSelectBindingDto getSelectBindingDto){
        try {
            log.info("TraceMdmQrCodeController-cancelOrderQueryQrOrBr 请求:"+getSelectBindingDto);
            return iTraceMdmQrCodeService.cancelOrderQueryQrOrBr(getSelectBindingDto);
        } catch (Exception e) {
            log.error("cancelOrderQueryQrOrBr error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * @Description: 服务商取消订单(单条)《弃用》
     * @throws
     * @author ljs
     * @date 2021/11/18
     */
    @ApiOperation(value="服务商取消订单(单条)", notes="服务商取消订单(单条)",produces = "application/json")
    @PostMapping(value = "/getSpCancellationOfOrderSingle")
    public ResponseResult getSpCancellationOfOrderSingle(@Validated @RequestBody GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto){
        try {
            log.info("TraceMdmQrCodeController-getSpCancellationOfOrderSingle 请求:"+getSpCancellationOfOrderSingleDto);
            return iTraceMdmQrCodeService.getSpCancellationOfOrderSingle(getSpCancellationOfOrderSingleDto);
        } catch (Exception e) {
            log.error("getSpCancellationOfOrderSingle error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }



    @PostMapping(value = "/syncProductionWeekByBarCode")
    @ApiOperation(value = "通过barCode同步ProductionWeek", notes = "通过barCode同步ProductionWeek", produces = "application/json")
    public ResponseResult syncProductionWeekByBarCode() {
        try {
            iTraceMdmQrCodeService.syncProductionWeekByBarCode();
            return ResponseResult.seccess();
        } catch (Exception e) {
            log.error("syncProductionWeekByBarCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    /**
     * @Description: 服务商删单
     * @throws
     * @author ljs
     * @date 2021/11/23
     */
    @ApiOperation(value="服务商删单", notes="服务商删单",produces = "application/json")
    @PostMapping(value = "/spDelectTraceTrans")
    public ResponseResult spDelectTraceTrans(@Validated @RequestBody GetDnCodeListDto getDnCodeListDto){
        try {
            log.info("TraceMdmQrCodeController-spDelectTraceTrans 请求:"+getDnCodeListDto);
            return iTraceTransService.spDelectTraceTrans(getDnCodeListDto);
        } catch (Exception e) {
            log.error("spDelectTraceTrans error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * @Description: SP发货SP，根据发货单号获取列表
     * @throws
     * @author liuhaowen
     * @date 2021/11/23 17:04
     */
    @PostMapping(value = "/getSapDnCodeListToSP")
    @ApiOperation(value = "SP发货SP，根据发货单号获取列表", notes = "SP发货SP，根据发货单号获取列表", produces = "application/json")
    public ResponseResult getSapDnCodeListToSP(@Validated @RequestBody GetDnCodeListDto getDnCodeListDto) {
        try {
            return iTraceMdmQrCodeService.getSapDnCodeListToSP(getDnCodeListDto);
        } catch (Exception e) {
            log.error("getSapDnCodeListToSP error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }



    /**
     * @Description: SP发货SP确认接口
     * @throws
     * @author liuhaowen
     * @date 2021/11/23 17:04
     */
    @PostMapping(value = "/spConfirmOrder")
    @ApiOperation(value = "SP发货SP确认接口", notes = "SP发货SP确认接口", produces = "application/json")
    public ResponseResult spConfirmOrder(@Validated @RequestBody SpConfirmToSpDto spConfirmToSpDto) {
        String lockkey = "schedule_sp_confirm_order:userCode_";
        String value = UUID.randomUUID().toString();
        log.info("TraceMdmQrCodeController-spConfirmOrder start:"+spConfirmToSpDto);
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode()+spConfirmToSpDto.getDnCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            return iTraceMdmQrCodeService.spConfirmOrder(spConfirmToSpDto);
        } catch (Exception e) {
            log.error("spConfirmOrder error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }


    /**
     * @throws
     * @Description: 仓库绑定
     * @author ljs
     * @date 2021/12/20
     */
    @PostMapping(value = "/saveCdcBindingTrans")
    @ApiOperation(value = "仓库绑定", notes = "仓库绑定", produces = "application/json")
    public ResponseResult saveCdcBindingTrans(@Validated @RequestBody GetBindingQrCodeDto getBindingTransDto) {
        String lockkey = "schedule_save_cdc_binding_trans:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            log.info("TraceMdmQrCodeController-saveCdcBindingTrans 请求： " + getBindingTransDto);
            return iTraceMdmQrCodeService.saveCdcBindingTrans(getBindingTransDto,Constant.USER_TYPE.USER_CDC);
        } catch (Exception e) {
            log.error("saveCdcBindingTrans error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     *
     * @param getSelectBindingDto
     * @return
     */
    @PostMapping(value = "/selectTraceTransByBarCode")
    @ApiOperation(value = "根据条形码查询TraceTrans", notes = "根据条形码查询TraceTrans<轮胎流转详情>", produces = "application/json")
    public ResponseResult selectTraceTransByBarCode(@Validated @RequestBody GetSelectBindingDto getSelectBindingDto) {
        try {
            if (StringUtils.isNotBlank(getSelectBindingDto.getBarCode())) {
                return iTraceTransService.selectListByBarCode(getSelectBindingDto);
            }
        } catch (Exception e) {
            log.error("selectTraceTransByBarCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
        return  new ResponseResult() ;
    }


    /**
     * @throws
     * @Description: 服务商扫码出库过程记录汇总统计
     * @author ljs
     * @date 2022/3/9
     */
    @PostMapping(value = "/getSelectTraceMdmOperationRecord")
    @ApiOperation(value = "服务商扫码出库过程记录汇总统计", notes = "服务商扫码出库过程记录汇总统计", produces = "application/json")
    public ResponseResult getSelectTraceMdmOperationRecordList(@Validated @RequestBody GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto) {
        try {
            return traceMdmOperationRecordService.getSelectTraceMdmOperationRecordList(getSelectTraceMdmOperationRecordDto,Constant.PAGETYPE.PAGETYPE_YES);
        } catch (Exception e) {
            log.error("getSelectTraceMdmOperationRecord error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    //  ---------------------------------------------cdc 入库相关信息 start---------分割线 ----------------------------------------------------------------
    @PostMapping(value = "/getCdcInDnCodeList")
    @ApiOperation(value = "根据货单号获取列表(cdc入库)", notes = "根据货单号获取列表(cdc入库)", produces = "application/json")
    public ResponseResult getCdcInDnCodeList(@Validated @RequestBody GetDnCodeListDto getDnCodeListDto) {
        try {
            return iTraceMdmQrCodeService.getCdcInDnCodeList(getDnCodeListDto);
        } catch (Exception e) {
            log.error("getCdcInDnCodeList error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    @PostMapping(value = "/cdcCreateInTrans")
    @ApiOperation(value = "cdc入库(经销商退回仓库，仓库进行入库操作)", notes = "cdc入库(经销商退回仓库，仓库进行入库操作)", produces = "application/json")
    public ResponseResult cdcBindingTrans(@Validated @RequestBody GetBindingQrCodeDto getBindingTransDto) {
        String lockkey = "schedule_cdcBindingTrans:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            return iTraceMdmQrCodeService.cdcBindingTrans(getBindingTransDto, Constant.USER_TYPE.USER_CDC);
        } catch (Exception e) {
            log.error("cdcCreateInTrans error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    //  ---------------------------------------------cdc 入库相关信息 end---------分割线 ----------------------------------------------------------------

    /**
     *@description 保存cdc出库，经销商出库、经销商转库的缓存数据（扫描过的数据）
     *@params  [cacheType:1,2:仓库，3sp出库，4sp转库, getSelectBindingDto, checkInAndOut, checkDataresponseResult：校验成功后返回的数据]
     *@return  com.winchannel.traceability.commons.response.ResponseResult
     *@author dyq
     *@date  2022/9/19
     */
    private  ResponseResult getCacheResponseResult(Integer cacheType,GetSelectBindingDto getSelectBindingDto,CheckInAndOutDto checkInAndOut, ResponseResult checkDataresponseResult) throws Exception {
        if(cacheType ==1){
            if(StringUtils.isNotBlank(checkInAndOut.getDnCode())){
                log.info("仓库出库条形码校验成功，且将数据保存数据库缓存中，checkDataresponseResult：{}",checkDataresponseResult);
                if(checkDataresponseResult.getCode()== BusinessCode.CODE_OK){
                    CheckInAndOutVo dataResult = (CheckInAndOutVo)checkDataresponseResult.getData();
                    ScanQrCodeCacheDto scanQrCodeCacheDto = new ScanQrCodeCacheDto();
                    scanQrCodeCacheDto.setCacheType(1);
                    scanQrCodeCacheDto.setDnCode(checkInAndOut.getDnCode());
                    scanQrCodeCacheDto.setQrCode(dataResult.getQrCode());
                    scanQrCodeCacheDto.setBarCode(dataResult.getBarCode());
                    scanQrCodeCacheDto.setSkuCode(dataResult.getSkuCode());
                    scanQrCodeCacheDto.setSkuCodeList(checkInAndOut.getSkuCodeList());
                    ResponseResult responseResult = iTraceMdmQrCodeService.scanQrCodeCache(scanQrCodeCacheDto);
                    if(responseResult.getCode()==BusinessCode.CODE_OK){
                        // 返回原有校验信息
                        return checkDataresponseResult;
                    }else{
                        // 返回保存缓存失败信息
                        return responseResult;
                    }
                }else{
                    // 返回原有校验信息
                    return checkDataresponseResult;
                }
            }else{
                // 返回原有校验信息
                return checkDataresponseResult;
            }
        }else if(cacheType ==2){
            if(StringUtils.isNotBlank(getSelectBindingDto.getDnCode())){
                log.info("仓库出库二维码校验成功，且将数据保存数据库缓存中，checkDataresponseResult：{}",checkDataresponseResult);
                if(checkDataresponseResult.getCode()== BusinessCode.CODE_OK){
                    CheckInAndOutVo dataResult = (CheckInAndOutVo)checkDataresponseResult.getData();
                    ScanQrCodeCacheDto scanQrCodeCacheDto = new ScanQrCodeCacheDto();
                    scanQrCodeCacheDto.setCacheType(1);
                    scanQrCodeCacheDto.setDnCode(getSelectBindingDto.getDnCode());
                    scanQrCodeCacheDto.setQrCode(dataResult.getQrCode());
                    scanQrCodeCacheDto.setBarCode(dataResult.getBarCode());
                    scanQrCodeCacheDto.setSkuCode(dataResult.getSkuCode());
                    scanQrCodeCacheDto.setSkuCodeList(getSelectBindingDto.getSkuCodeList());
                    ResponseResult responseResult = iTraceMdmQrCodeService.scanQrCodeCache(scanQrCodeCacheDto);
                    if(responseResult.getCode()==BusinessCode.CODE_OK){
                        // 返回原有校验信息
                        return checkDataresponseResult;
                    }else{
                        // 返回保存缓存失败信息
                        return responseResult;
                    }
                }else{
                    // 返回原有校验信息
                    return checkDataresponseResult;
                }
            }else{
                // 返回原有校验信息
                return checkDataresponseResult;
            }
        }else if(cacheType ==3){
            if(StringUtils.isNotBlank(checkInAndOut.getOrderNo())){
                log.info("经销商出库校验成功，且将数据保存数据库缓存中，checkDataresponseResult：{}",checkDataresponseResult);
                if(checkDataresponseResult.getCode()== BusinessCode.CODE_OK){
                    CheckInAndOutVo dataResult = (CheckInAndOutVo)checkDataresponseResult.getData();
                    ScanQrCodeCacheDto scanQrCodeCacheDto = new ScanQrCodeCacheDto();
                    scanQrCodeCacheDto.setCacheType(2);
                    scanQrCodeCacheDto.setOrderNo(checkInAndOut.getOrderNo());
                    scanQrCodeCacheDto.setQrCode(dataResult.getQrCode());
                    scanQrCodeCacheDto.setBarCode(dataResult.getBarCode());
                    scanQrCodeCacheDto.setSkuCode(dataResult.getSkuCode());
                    scanQrCodeCacheDto.setSkuCodeList(checkInAndOut.getSkuCodeList());
                    scanQrCodeCacheDto.setGpsLat(checkInAndOut.getGpsLat());
                    scanQrCodeCacheDto.setGpsLon(checkInAndOut.getGpsLon());
                    ResponseResult responseResult = iTraceMdmQrCodeService.scanQrCodeCache(scanQrCodeCacheDto);
                    if(responseResult.getCode()==BusinessCode.CODE_OK){
                        // 返回原有校验信息
                        return checkDataresponseResult;
                    }else{
                        // 返回保存缓存失败信息
                        return responseResult;
                    }
                }else{
                    // 返回原有校验信息
                    return checkDataresponseResult;
                }
            }else{
                // 返回原有校验信息
                return checkDataresponseResult;
            }
        }else if(cacheType ==4){
            if(StringUtils.isNotBlank(checkInAndOut.getDnCode())){
                log.info("经销商转库校验成功，且将数据保存数据库缓存中，checkDataresponseResult：{}",checkDataresponseResult);
                if(checkDataresponseResult.getCode()== BusinessCode.CODE_OK){
                    CheckInAndOutVo dataResult = (CheckInAndOutVo)checkDataresponseResult.getData();
                    ScanQrCodeCacheDto scanQrCodeCacheDto = new ScanQrCodeCacheDto();
                    scanQrCodeCacheDto.setCacheType(3);
                    scanQrCodeCacheDto.setDnCode(checkInAndOut.getDnCode());
                    scanQrCodeCacheDto.setQrCode(dataResult.getQrCode());
                    scanQrCodeCacheDto.setBarCode(dataResult.getBarCode());
                    scanQrCodeCacheDto.setSkuCode(dataResult.getSkuCode());
                    scanQrCodeCacheDto.setSkuCodeList(checkInAndOut.getSkuCodeList());
                    ResponseResult responseResult = iTraceMdmQrCodeService.scanQrCodeCache(scanQrCodeCacheDto);
                    if(responseResult.getCode()==BusinessCode.CODE_OK){
                        // 返回原有校验信息
                        return checkDataresponseResult;
                    }else{
                        // 返回保存缓存失败信息
                        return responseResult;
                    }
                }else{
                    // 返回原有校验信息
                    return checkDataresponseResult;
                }
            }else{
                // 返回原有校验信息
                return checkDataresponseResult;
            }
        }else{
            return ResponseResult.error("类型错误");
        }
    }

    /**
     *@description 保存cdc出库，经销商出库、经销商转库的缓存数据（扫描过的数据）(保存缓存数据加入锁)
     *@params  [cacheType:1,2:仓库，3sp出库，4sp转库, getSelectBindingDto, checkInAndOut, checkDataresponseResult：校验成功后返回的数据]
     *@return  com.winchannel.traceability.commons.response.ResponseResult
     *@author dyq
     *@date  2023/06/29
     */
    private  ResponseResult getCacheResponseResultNew(Integer cacheType,GetSelectBindingDto getSelectBindingDto,CheckInAndOutDto checkInAndOut, ResponseResult checkDataresponseResult) throws Exception {
        if(cacheType ==1){
            if(StringUtils.isNotBlank(checkInAndOut.getDnCode())){
                log.info("仓库出库条形码校验成功，且将数据保存数据库缓存中，checkDataresponseResult：{}",checkDataresponseResult);
                if(checkDataresponseResult.getCode()== BusinessCode.CODE_OK){
                    CheckInAndOutVo dataResult = (CheckInAndOutVo)checkDataresponseResult.getData();

                    String lockkey = "cdcCheckOut:qrBarCode_"+ checkInAndOut.getDnCode()+":"+dataResult.getQrCode()+":"+dataResult.getBarCode();
                    String value = UUID.randomUUID().toString();
                    try {
                        if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 15, TimeUnit.SECONDS)){
                            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "正在扫码中");
                        }
                        ScanQrCodeCacheDto scanQrCodeCacheDto = new ScanQrCodeCacheDto();
                        scanQrCodeCacheDto.setCacheType(1);
                        scanQrCodeCacheDto.setDnCode(checkInAndOut.getDnCode());
                        scanQrCodeCacheDto.setQrCode(dataResult.getQrCode());
                        scanQrCodeCacheDto.setBarCode(dataResult.getBarCode());
                        scanQrCodeCacheDto.setSkuCode(dataResult.getSkuCode());
                        scanQrCodeCacheDto.setSkuCodeList(checkInAndOut.getSkuCodeList());
                        ResponseResult responseResult = iTraceMdmQrCodeService.scanQrCodeCache(scanQrCodeCacheDto);
                        if(responseResult.getCode()==BusinessCode.CODE_OK){
                            // 返回原有校验信息
                            return checkDataresponseResult;
                        }else{
                            // 返回保存缓存失败信息
                            return responseResult;
                        }
                    } catch (Exception e) {
                        log.error("仓库出库条形码校验成功，且将数据保存数据库缓存中 error:{},{}",e.getMessage(),e);
                        return ResponseResult.error();
                    }finally {
                        if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                            stringRedisTemplate.delete(lockkey);
                        }
                    }

                }else{
                    // 返回原有校验信息
                    return checkDataresponseResult;
                }
            }else{
                // 返回原有校验信息
                return checkDataresponseResult;
            }
        }else if(cacheType ==2){
            if(StringUtils.isNotBlank(getSelectBindingDto.getDnCode())){
                log.info("仓库出库二维码校验成功，且将数据保存数据库缓存中，checkDataresponseResult：{}",checkDataresponseResult);
                if(checkDataresponseResult.getCode()== BusinessCode.CODE_OK){
                    CheckInAndOutVo dataResult = (CheckInAndOutVo)checkDataresponseResult.getData();

                    String lockkey = "cdcCheckOut:qrBarCode_"+ checkInAndOut.getDnCode()+":"+dataResult.getQrCode()+":"+dataResult.getBarCode();
                    String value = UUID.randomUUID().toString();
                    try {
                        if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 15, TimeUnit.SECONDS)){
                            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "正在扫码中");
                        }
                        ScanQrCodeCacheDto scanQrCodeCacheDto = new ScanQrCodeCacheDto();
                        scanQrCodeCacheDto.setCacheType(1);
                        scanQrCodeCacheDto.setDnCode(getSelectBindingDto.getDnCode());
                        scanQrCodeCacheDto.setQrCode(dataResult.getQrCode());
                        scanQrCodeCacheDto.setBarCode(dataResult.getBarCode());
                        scanQrCodeCacheDto.setSkuCode(dataResult.getSkuCode());
                        scanQrCodeCacheDto.setSkuCodeList(getSelectBindingDto.getSkuCodeList());
                        ResponseResult responseResult = iTraceMdmQrCodeService.scanQrCodeCache(scanQrCodeCacheDto);
                        if(responseResult.getCode()==BusinessCode.CODE_OK){
                            // 返回原有校验信息
                            return checkDataresponseResult;
                        }else{
                            // 返回保存缓存失败信息
                            return responseResult;
                        }
                    } catch (Exception e) {
                        log.error("仓库出库二维码校验成功，且将数据保存数据库缓存中 error:{},{}",e.getMessage(),e);
                        return ResponseResult.error();
                    }finally {
                        if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                            stringRedisTemplate.delete(lockkey);
                        }
                    }

                }else{
                    // 返回原有校验信息
                    return checkDataresponseResult;
                }
            }else{
                // 返回原有校验信息
                return checkDataresponseResult;
            }
        }else if(cacheType ==3){
            if(StringUtils.isNotBlank(checkInAndOut.getOrderNo())){
                log.info("经销商出库校验成功，且将数据保存数据库缓存中，checkDataresponseResult：{}",checkDataresponseResult);
                if(checkDataresponseResult.getCode()== BusinessCode.CODE_OK){
                    CheckInAndOutVo dataResult = (CheckInAndOutVo)checkDataresponseResult.getData();

                    String lockkey = "spCheckOut:qrBarCode_"+ checkInAndOut.getOrderNo()+":"+dataResult.getQrCode()+":"+dataResult.getBarCode();
                    String value = UUID.randomUUID().toString();
                    try {
                        if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 15, TimeUnit.SECONDS)){
                            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "正在扫码中");
                        }
                        ScanQrCodeCacheDto scanQrCodeCacheDto = new ScanQrCodeCacheDto();
                        scanQrCodeCacheDto.setCacheType(2);
                        scanQrCodeCacheDto.setOrderNo(checkInAndOut.getOrderNo());
                        scanQrCodeCacheDto.setQrCode(dataResult.getQrCode());
                        scanQrCodeCacheDto.setBarCode(dataResult.getBarCode());
                        scanQrCodeCacheDto.setSkuCode(dataResult.getSkuCode());
                        scanQrCodeCacheDto.setSkuCodeList(checkInAndOut.getSkuCodeList());
                        ResponseResult responseResult = iTraceMdmQrCodeService.scanQrCodeCache(scanQrCodeCacheDto);
                        if(responseResult.getCode()==BusinessCode.CODE_OK){
                            // 返回原有校验信息
                            return checkDataresponseResult;
                        }else{
                            // 返回保存缓存失败信息
                            return responseResult;
                        }
                    } catch (Exception e) {
                        log.error("经销商出库校验成功，且将数据保存数据库缓存中 error:{},{}",e.getMessage(),e);
                        return ResponseResult.error();
                    }finally {
                        if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                            stringRedisTemplate.delete(lockkey);
                        }
                    }


                }else{
                    // 返回原有校验信息
                    return checkDataresponseResult;
                }
            }else{
                // 返回原有校验信息
                return checkDataresponseResult;
            }
        }else if(cacheType ==4){
            if(StringUtils.isNotBlank(checkInAndOut.getDnCode())){
                log.info("经销商转库校验成功，且将数据保存数据库缓存中，checkDataresponseResult：{}",checkDataresponseResult);
                if(checkDataresponseResult.getCode()== BusinessCode.CODE_OK){
                    CheckInAndOutVo dataResult = (CheckInAndOutVo)checkDataresponseResult.getData();

                    String lockkey = "spoutCheckOut:qrBarCode_"+ checkInAndOut.getDnCode()+":"+dataResult.getQrCode()+":"+dataResult.getBarCode();
                    String value = UUID.randomUUID().toString();
                    try {
                        if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 15, TimeUnit.SECONDS)){
                            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "正在扫码中");
                        }
                        ScanQrCodeCacheDto scanQrCodeCacheDto = new ScanQrCodeCacheDto();
                        scanQrCodeCacheDto.setCacheType(3);
                        scanQrCodeCacheDto.setDnCode(checkInAndOut.getDnCode());
                        scanQrCodeCacheDto.setQrCode(dataResult.getQrCode());
                        scanQrCodeCacheDto.setBarCode(dataResult.getBarCode());
                        scanQrCodeCacheDto.setSkuCode(dataResult.getSkuCode());
                        scanQrCodeCacheDto.setSkuCodeList(checkInAndOut.getSkuCodeList());
                        ResponseResult responseResult = iTraceMdmQrCodeService.scanQrCodeCache(scanQrCodeCacheDto);
                        if(responseResult.getCode()==BusinessCode.CODE_OK){
                            // 返回原有校验信息
                            return checkDataresponseResult;
                        }else{
                            // 返回保存缓存失败信息
                            return responseResult;
                        }
                    } catch (Exception e) {
                        log.error("经销商转库校验成功，且将数据保存数据库缓存中 error:{},{}",e.getMessage(),e);
                        return ResponseResult.error();
                    }finally {
                        if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                            stringRedisTemplate.delete(lockkey);
                        }
                    }

                }else{
                    // 返回原有校验信息
                    return checkDataresponseResult;
                }
            }else{
                // 返回原有校验信息
                return checkDataresponseResult;
            }
        }else{
            return ResponseResult.error("类型错误");
        }
    }




    @PostMapping(value = "/scanQrCodeCache")
    @ApiOperation(value = "服务商出库、仓库出库、服务商入库扫码缓存", notes = "服务商出库、仓库出库、服务商入库扫码缓存", produces = "application/json")
    public ResponseResult scanQrCodeCache(@Validated @RequestBody ScanQrCodeCacheDto scanQrCodeCacheDto) {
        String lockkey = "schedule_scanQrCodeCache:userCode_";
        String value = UUID.randomUUID().toString();
        try {
            CustomerInfo customerInfo = UserUtil.getUserData().getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            return iTraceMdmQrCodeService.scanQrCodeCache(scanQrCodeCacheDto);
        } catch (Exception e) {
            log.error("scanQrCodeCache error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    /**
     *@description 刪除已扫的条形码二维码记录信息
     *@params
     *@return
     *@author dyq
     *@date  2022/9/20
     */
    @ApiOperation(value = "删除已扫二维码和条形码的缓存信息", notes = "删除已扫二维码和条形码的缓存信息", produces = "application/json")
    @PostMapping(value = "/deleteDraftQrCodeTraceTransData")
    public ResponseResult deleteDraftQrCodeTraceTransData(@RequestBody CheckInAndOutDto checkInAndOut) throws Exception {
        return traceTransService.deleteDraftQrCodeTraceTransData(checkInAndOut);
    }

    // ---------------------------------------------- sp 逐条退货更改分割线 start ---------------------------------------------
    /**
     * @Description: 根据CustCode调用B2B查询订单号
     * @throws
     * @author ljs
     * @date 2021/8/2
     */
    @ApiOperation(value="根据CustCode调用B2B查询退款订单号", notes="根据CustCode调用B2B查询订单号",produces = "application/json")
    @PostMapping(value = "/getReturnGoodsByCustCode")
    public ResponseResult<GetOrderNumberListVo> getReturnGoodsByCustCode(@Validated @RequestBody GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto){
        try {
            log.info("TraceMdmQrCodeController-getReturnGoodsByCustCode 请求:"+getRestTemplateByCustCodeDto);
            return iTraceTransService.getReturnGoodsByCustCode(getRestTemplateByCustCodeDto);
           /* //新的方式查询订单包含normal全新逻辑
            return iTraceTransService.getReturnGoodsByCustCodeNew(getRestTemplateByCustCodeDto);*/
        } catch (Exception e) {
            log.error("getReturnGoodsByCustCode error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }


    @ApiOperation(value="根据订单号调用B2B查询订单详情", notes="根据订单号调用B2B查询订单详情",produces = "application/json")
    @PostMapping(value = "/getReturnGoodsDetailByOrderNo")
    public ResponseResult getReturnGoodsDetailByOrderNo( @RequestBody GetRestTemplateByOrderCodeDto getRestTemplateByOrderCodeDto){
        try {
            log.info("TraceMdmQrCodeController-getReturnGoodsDetailByOrderNo 请求:"+getRestTemplateByOrderCodeDto);
            if(getRestTemplateByOrderCodeDto!= null && getRestTemplateByOrderCodeDto.getOrderNo() == null ){
                return ResponseResult.error("订单号不能为空");
            }
            return iTraceTransService.getReturnGoodsDetailByOrderNo(getRestTemplateByOrderCodeDto);
        } catch (Exception e) {
            log.error("getReturnGoodsDetailByOrderNo error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }
    @ApiOperation(value="服务商通过订单号取消订单并通过条形码或二维码带出信息(单条) ", notes="服务商通过订单号取消订单并通过条形码或二维码带出信息(单条) ",produces = "application/json")
    @PostMapping(value = "/cancelSingleOrderQueryQrOrBr")
    public ResponseResult cancelSingleOrderQueryQrOrBr(@Validated @RequestBody CancelOrderBaseDto cancelOrderBaseDto){
        try {
            log.info("TraceMdmQrCodeController-cancelSingleOrderQueryQrOrBr 请求:"+cancelOrderBaseDto);
            return iTraceMdmQrCodeService.cancelSingleOrderQueryQrOrBr(cancelOrderBaseDto);
        } catch (Exception e) {
            log.error("cancelSingleOrderQueryQrOrBr error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /**
     * 逐条扫码取消订单
     * @param getSpCancellationOfOrderSingleDto
     * @return
     */
    @ApiOperation(value="服务商确认取消订单 ", notes="服务商确认取消订单",produces = "application/json")
    @PostMapping(value = "/cancelSingleOrderSure")
    public ResponseResult cancelSingleOrderSure(@Validated @RequestBody GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto){
        try {
            log.info("TraceMdmQrCodeController-- cancelSingleOrderSure 请求:"+getSpCancellationOfOrderSingleDto);
            return iTraceMdmQrCodeService.cancelSingleOrderSure(getSpCancellationOfOrderSingleDto);
        } catch (Exception e) {
            log.error("cancelSingleOrderSure error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    /*
     * 整单取消详见 getSpCancellationOfOrder方法
     */


    @ApiOperation(value="服务商确认取消订单前检查数量 ", notes="服务商确认取消订单前检查数量",produces = "application/json")
    @PostMapping(value = "/checkSingleOrderSure")
    public ResponseResult checkSingleOrderSure(@Validated @RequestBody GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto){
        try {
            log.info("TraceMdmQrCodeController-- checkSingleOrderSure 请求:"+getSpCancellationOfOrderSingleDto);
            return iTraceMdmQrCodeService.checkSingleOrderSure(getSpCancellationOfOrderSingleDto);
        } catch (Exception e) {
            log.error("checkSingleOrderSure error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

    // ---------------------------------------------- sp 逐条退货更改分割线end ---------------------------------------------
    // ----------------------------------------------sp多仓-------------------------------------------------------
    @ApiOperation(value="服务商多仓出库数据统计 ", notes="服务商多仓出库数据统计",produces = "application/json")
    @PostMapping(value = "/moreSpcdcStatics")
    public ResponseResult moreSpcdcStatics(@RequestBody GetSpcdcOutStaticDto getSpcdcOutStaticDto){
        log.info("TraceMdmQrCodeController-- GetSpcdcOutStaticDto 请求:"+getSpcdcOutStaticDto);
        return traceTransService.moreSpcdcStatics(getSpcdcOutStaticDto);

    }

    @ApiOperation(value = "刷新标签打印Do单号（日常运维用）", notes = "刷新标签打印Do单号（日常运维用）", produces = "application/json")
    @PostMapping(value = "/autoRefreshLabelPrintDo")
    public ResponseResult autoRefreshLabelPrintDo() {
        try {
            log.info("==####刷新标签打印Do单号 start ~");
            iTraceMdmQrCodeService.autoRefreshLabelPrintDo("");
            return ResponseResult.seccess();
        } catch (Exception e) {
            log.error("getCdcCheckInAndOut error:{},{}",e.getMessage(),e);
            return ResponseResult.error();
        }
    }

}
