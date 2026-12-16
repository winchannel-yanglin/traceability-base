package com.winchannel.traceability.business.service.impl;


import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.business.mapper.RtmOrderMasterDataDetailsMapper;
import com.winchannel.traceability.business.mapper.RtmOrderMasterDataMapper;
import com.winchannel.traceability.business.mapper.TraceTransMapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.DateUtil;
import com.winchannel.traceability.business.util.UrlUtils;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.checkinandout.dto.AfterSaleScanDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSelectBindingDto;
import com.winchannel.traceability.commons.domain.checkinandout.vo.CheckInAndOutVo;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.domain.traceability.vo.GetWholeOrderReturnDetailsVo;
import com.winchannel.traceability.commons.domain.traceability.vo.MasterDataDetailsVo;
import com.winchannel.traceability.commons.domain.traceability.vo.TailListVo;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author renlf
 * @Description
 * @Date 2022/5/24
 **/
@Service
@Slf4j
public class TailReturnGoodsServiceImpl  implements TailReturnGoodsService {

    @Value("${httpClient.url}")
    public String httpClientUrl;


    @Resource
    RtmOrderMasterDataMapper rtmOrderMasterDataMapper;
    @Resource
    RtmOrderMasterDataDetailsMapper rtmOrderMasterDataDetailsMapper;
    @Resource
    RtmOrderMasterDataDetailsService rtmOrderMasterDataDetailsService;
    @Resource
    TraceTransMapper traceTransMapper;
    @Resource
    TraceMdmQrCodeService traceMdmQrCodeService;
    @Resource
    UserInfoService userInfoService;
    @Resource
    TraceTransService traceTransService;
    @Resource
    OrderNoRecordService orderNoRecordService;
    @Autowired
    StringRedisTemplate stringRedisTemplate;
    @Autowired
    TraceMdmProductService traceMdmProductService;
    @Autowired
    CheckInAndOutService checkInAndOutService;
    @Autowired
    TraceMdmQrCodeHashService traceMdmQrCodeHashService;

    @Autowired
    @Lazy
    TailInteractiveService tailInteractiveService;

    /**
     * 待取消订单状态
     */
    private static final List<String> waitCancelStatusList = Arrays.asList(Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.cancelled_delivered,Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded,Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed);



    @Override
    public List<TailListVo> getWholeOrderReturnList(TailReturnForm form) throws JsonProcessingException {
        //获取当前登录用户信息
        UserUtilVo userData = UserUtil.getUserData();
        User user = userData.getUser();

        List<String>  secondLevelOrderStatus  = new ArrayList<>();
        QueryWrapper qw = new QueryWrapper();
        qw.eq("order_type",Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
        qw.eq("order_status", Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
        qw.in("second_level_order_status",Arrays.asList(Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled
                ,Constant.RTM_ORDER_TWO_LEVEL_STATUS.cancelled_delivered,Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded,Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed));
        qw.eq("source", Constant.SOURCE.WAREHOUSE_LINK);
        if (!StringUtils.isEmpty(form.getOrderNo())){
            qw.like("order_no", form.getOrderNo());
        }
        if (!StringUtils.isEmpty(form.getSpCode())){
            qw.eq("sp_code", form.getSpCode());
        }
        if (!StringUtils.isEmpty(form.getSpName())){
            qw.like("sp_name", form.getSpName());
        }

        //20240703-仓库整单退货列表查询优化 进行权限控制，哪个仓库出库的哪个仓库退货（管理员角色，可以查所有）
        log.info("==####仓库整单退货列表查询优化 进行权限控制，哪个仓库出库的哪个仓库退货，当前用户custId:{},userType:{}",user.getCustId(),user.getType());
        if(!StringUtils.isEmpty(user.getCustId()) && Constant.USER_TYPE.USER_CDC.equalsIgnoreCase(user.getType())){
            List<String> custCodeList = rtmOrderMasterDataMapper.getUserCodeById(user.getCustId());
            log.info("==####仓库整单退货列表，根据custId:{}，获取到的custCodeList:{}",user.getCustId(),JsonUtil.toJSONString(custCodeList));
            if(CollectionUtils.isNotEmpty(custCodeList)){
                qw.in("updated_by",custCodeList);
            }
        }

        List<RtmOrderMasterData> list = rtmOrderMasterDataMapper.selectList(qw);

        List<TailListVo> resultList = BeanUtil.copyList(list, TailListVo.class);
        return resultList;
    }

    @Override
    public GetWholeOrderReturnDetailsVo getWholeOrderReturnDetails(TailReturnForm form) {
        GetWholeOrderReturnDetailsVo getWholeOrderReturnDetailsVo  = new GetWholeOrderReturnDetailsVo();
        RtmOrderMasterData rtmOrderMasterData = rtmOrderMasterDataMapper.selectOne(new LambdaQueryWrapper<RtmOrderMasterData>()
                .eq(RtmOrderMasterData::getOrderNo, form.getOrderNo())
                .eq(RtmOrderMasterData::getIsDeleted, 0));
        List<RtmOrderMasterDataDetails> rtmOrderMasterDataDetails = rtmOrderMasterDataDetailsMapper.selectList(new LambdaQueryWrapper<RtmOrderMasterDataDetails>()
                .eq(RtmOrderMasterDataDetails::getOrderNo, rtmOrderMasterData.getOrderNo())
                .eq(RtmOrderMasterDataDetails::getIsDeleted, 0));
        List<MasterDataDetailsVo> tailListVos = BeanUtil.copyList(rtmOrderMasterDataDetails, MasterDataDetailsVo.class);
        tailListVos.forEach(tLVo -> {
            Integer selectCount = traceTransMapper.selectCount(new LambdaQueryWrapper<TraceTrans>()
                    .eq(TraceTrans::getSkuCode, tLVo.getSkuCode())
                    .eq(TraceTrans::getCustType, Constant.USER_TYPE.USER_CDC)
                    .eq(TraceTrans::getTransType, Constant.TRANSTYPE.OUT)
                    .eq(TraceTrans::getOrderNo, tLVo.getOrderNo()));
            tLVo.setCscnNum(selectCount);
        });
        getWholeOrderReturnDetailsVo.setOrderNo(rtmOrderMasterData.getOrderNo());
        getWholeOrderReturnDetailsVo.setRelCode(rtmOrderMasterData.getRelCode());
        getWholeOrderReturnDetailsVo.setRelName(rtmOrderMasterData.getRelName());
        getWholeOrderReturnDetailsVo.setList(tailListVos);
        return getWholeOrderReturnDetailsVo;
    }





    @Override
    @Transactional
    public ResponseResult tailCancellationOfOrder(GetSpCancellationOfOrderDto getSpCancellationOfOrderDto) {
        CustomerInfo infoBean = null;
        try {
            infoBean = UserUtil.getUserData().getCustomerInfo();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
        String userCustCode = infoBean.getCustCode();
        String usetName = null;
        try {
            usetName = UserUtil.getUserData().getUser().getCode();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.USER_CDC, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(getSpCancellationOfOrderDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }

        RtmOrderMasterData rtmOrderMasterData1 = rtmOrderMasterDataMapper.selectOne(new LambdaQueryWrapper<RtmOrderMasterData>()
                .eq(RtmOrderMasterData::getOrderNo, getSpCancellationOfOrderDto.getOrderNo())
                .eq(RtmOrderMasterData::getIsDeleted, 0));
        if (Objects.isNull(rtmOrderMasterData1)) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrder-rtmOrderMasterData1: is  null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
        }
        if (Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE.equals(rtmOrderMasterData1.getOrderIssueType())) {
            QueryWrapper traceTransQueryWrapper = new QueryWrapper();
            traceTransQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
            List<TraceTrans> traceTransList = this.traceTransService.list(traceTransQueryWrapper);
            if (traceTransList.isEmpty()) {
                log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrder-traceTransList.isEmpty(): is  null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
            }

            //无出库记录
            traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
            traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
            List<TraceTrans> tList = this.traceTransService.list(traceTransQueryWrapper);
            if (tList.isEmpty()) {
                log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrder-tList.isEmpty(): is  null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095);
            }
            //添加记录
            String finalUsetName = usetName;
            tList.forEach(x -> {
                TraceTrans traceTransBean = new TraceTrans();
                traceTransBean.setQrCode(x.getQrCode());
                traceTransBean.setSapCustno(x.getSapCustno());
                traceTransBean.setCustName(x.getCustName());
                traceTransBean.setCustType(Constant.USER_TYPE.USER_CDC);
                traceTransBean.setTransType(Constant.TRANSTYPE.RETURN);
                traceTransBean.setTimeStamp(DateUtil.getDate());
                traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
                traceTransBean.setCreatedTime(new Date());
                traceTransBean.setCreatedBy(finalUsetName);
                traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                traceTransBean.setCustomerGpsId(x.getCustomerGpsId());
                traceTransBean.setVersion(0);
                traceTransBean.setBeadBarcode(x.getBeadBarcode());
                traceTransBean.setGyDoNumber(x.getGyDoNumber());
                traceTransBean.setSkuCode(x.getSkuCode());
                traceTransBean.setLinkType(x.getLinkType());
                traceTransBean.setOrderNo(getSpCancellationOfOrderDto.getOrderNo());
                traceTransService.save(traceTransBean);
            });
            //删除出库记录
            this.traceTransService.remove(traceTransQueryWrapper);
            //如果订单二级状态为22 根据需求删除草稿状态记录
            if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled.equals(rtmOrderMasterData1.getSecondLevelOrderStatus())){
                traceTransQueryWrapper = new QueryWrapper();
                traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
                traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.DRAFT);
                traceTransQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
                //删除出库记录
                this.traceTransService.remove(traceTransQueryWrapper);
            }
        }
        QueryWrapper qrQueryWrapper = new QueryWrapper();
        qrQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
        RtmOrderMasterData rtmOrderMasterData = new RtmOrderMasterData();
        rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
        rtmOrderMasterData.setUpdatedTime(new Date());
        rtmOrderMasterDataMapper.update(rtmOrderMasterData, qrQueryWrapper);

        OrderStatusForm rtmtoparm = new OrderStatusForm();
        rtmtoparm.setChannel(1);
        rtmtoparm.setOrderNo(Arrays.asList(getSpCancellationOfOrderDto.getOrderNo()));
        rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
        tailInteractiveService.toRtm(rtmtoparm);

        return new ResponseResult();
    }

    @Override
    public List<TailListVo> getSingleOrderReturnList(TailReturnForm form) throws JsonProcessingException {
        //获取当前登录用户信息
        UserUtilVo userData = UserUtil.getUserData();
        User user = userData.getUser();

        QueryWrapper qw = new QueryWrapper();
        qw.eq("order_status", Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
        qw.eq("source", Constant.SOURCE.WAREHOUSE_LINK);
        qw.in("second_level_order_status",Arrays.asList(Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled
                ,Constant.RTM_ORDER_TWO_LEVEL_STATUS.cancelled_delivered,Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded,Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed,Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_succeeded));
        qw.eq("order_issue_type", Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE);
        if (!StringUtils.isEmpty(form.getOrderNo())){
            qw.like("order_no", form.getOrderNo());
        }

        //20240529-逐条退货列表查询优化 进行权限控制，哪个仓库出库的哪个仓库退货（管理员角色，则查所有）
        log.info("==####逐条退货列表查询优化 进行权限控制，哪个仓库出库的哪个仓库退货，当前登录用户custId:{},userType:{}",user.getCustId(),user.getType());
        if(!StringUtils.isEmpty(user.getCustId()) && Constant.USER_TYPE.USER_CDC.equalsIgnoreCase(user.getType())){
            List<String> custCodeList = rtmOrderMasterDataMapper.getUserCodeById(user.getCustId());
            log.info("==####逐条退货列表，根据custId:{}，获取到的custCodeList:{}",user.getCustId(),JsonUtil.toJSONString(custCodeList));
            if(CollectionUtils.isNotEmpty(custCodeList)){
                qw.in("updated_by",custCodeList);
            }
        }

        List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataMapper.selectList(qw);
        List<TailListVo> resultList = BeanUtil.copyList(rtmOrderMasterData, TailListVo.class);
        if(!StringUtils.isEmpty(resultList) && resultList.size()>0){
            resultList.forEach(grf->{
                //已扫总计
                Integer integer = traceTransService.getBaseMapper().selectCount(new LambdaQueryWrapper<TraceTrans>()
                        .eq(TraceTrans::getOrderNo, grf.getOrderNo())
                        .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                        .eq(TraceTrans::getIsDeleted, Constant.IS_DELETED.NOT_DELETED));
                grf.setScannedNum(integer);
            });
        }
        return resultList;
    }

    @Override
    public List<TailListVo> singleDetails(TailReturnForm form) {
        List<TailListVo> resultList = new ArrayList<>();
        List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataMapper.selectList(new LambdaQueryWrapper<RtmOrderMasterData>()
                .eq(RtmOrderMasterData::getOrderNo, form.getOrderNo()));
        Assert.isTrue(rtmOrderMasterData.size() > 0, "不存在该订单");

        List<TraceTrans> traceTrans = traceTransService.getBaseMapper().selectList(new LambdaQueryWrapper<TraceTrans>()
                .eq(TraceTrans::getOrderNo, form.getOrderNo())
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                .eq(TraceTrans::getIsDeleted, Constant.IS_DELETED.NOT_DELETED));
        if(traceTrans.size()>0){
            resultList = BeanUtil.copyList(traceTrans, TailListVo.class);
            resultList.forEach(rl->{
                //查询全量二维码信息
                QueryWrapper hashQueryWrapper = new QueryWrapper();
                hashQueryWrapper.eq("qr_code", rl.getQrCode());
                TraceMdmQrCodeHash traceMdmQrCodeHash = traceMdmQrCodeHashService.getOne(hashQueryWrapper);
                rl.setLongQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
            });
        }
        return resultList;
    }


    @Override
    public ResponseResult singleScan(GetSelectBindingDto getSelectBindingDto) throws Exception {
        String custCode = UserUtil.getUserData().getCustomerInfo().getCustCode();
        String barCode = getSelectBindingDto.getBarCode();
        String urlQrCode = getSelectBindingDto.getQrCode();
        String userCode = UserUtil.getUserData().getUser().getCode();
        //服务商取消订单根据条形码带出信息
        if (org.apache.commons.lang3.StringUtils.isNotBlank(barCode)) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-barCode: " + barCode);
            //返回vo
            CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("bead_barcode", barCode);
            qrCodQueryWrapper.orderByDesc("id");
            List<TraceMdmQrCode> traceMdmQrCodes = traceMdmQrCodeService.getBaseMapper().selectList(qrCodQueryWrapper);
            if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2108);
            }
            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
            QueryWrapper productQueryWrapper = new QueryWrapper();
            productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
            TraceMdmProduct traceMdmProduct = traceMdmProductService.getOne(productQueryWrapper);
//            //校验条形码是否存在
//            if (Objects.isNull(traceMdmProduct)) {
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
//            }
            //查看记录是否存在
            List<TraceTrans> TraceTransList = this.getTraceTransList(null, barCode, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
//            if (TraceTransList.isEmpty()) {
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2092);
//            }
//            List<TraceTrans> traceTransList = this.getTraceTransList(null, barCode, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_RETAILER);
//            if (!traceTransList.isEmpty()) {
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2094);
//            }
            TraceTrans traceTrans = TraceTransList.get(0);
            //检验出库人与当前登录人是否匹配
//            if (!custCode.equalsIgnoreCase(traceTrans.getSapCustno())) {
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2100);
//            }
            checkInAndOutVo.setQrCode(traceMdmQrCode.getQrCode());
            checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
            checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
            checkInAndOutVo.setOrderNo(traceTrans.getOrderNo());
            // 判断当前条码是否在服务商退货列表里
            List<String> orderNoList = getSelectBindingDto.getOrderNoList();
            if(orderNoList==null||orderNoList.size()==0){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2107);
            }else{
                if(!orderNoList.contains(traceTrans.getOrderNo())){
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2108);
                }
            }
            log.info("退货的订单号：" +traceTrans.getOrderNo());
            // 订单已退货数量
            Integer traceTransListByOrderNo = getTraceTransListByOrderNo(traceTrans.getOrderNo());
            log.info("退货的订单号对应的数量：" +traceTransListByOrderNo);
            // 订单总数
            Integer orderNum = getOrderNum(traceTrans.getOrderNo());
            if(traceTransListByOrderNo>=orderNum){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2106);
            }
            //查询全量二维码信息
            QueryWrapper hashQueryWrapper = new QueryWrapper();
            hashQueryWrapper.eq("qr_code", traceMdmQrCode.getQrCode());
            TraceMdmQrCodeHash traceMdmQrCodeHash = traceMdmQrCodeHashService.getOne(hashQueryWrapper);
            checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());

            //保存 扫码记录
            if(saveTransRedns(userCode,urlQrCode,barCode)){
                return new ResponseResult(checkInAndOutVo);
            }else{
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2105);
            }
        }
        log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-barCode: " + urlQrCode);
        //服务商取消订单根据二维码带出信息
        if (!UrlUtils.getCheckUrl(urlQrCode)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        String qrCode = UrlUtils.TruncateUrlPage(urlQrCode);
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
        //开始校验二维码
        List<String> qrCodeList = Arrays.asList(qrCode.split("!"));
        if (qrCodeList.size() < 5) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        //版本+唯一二维码 查询当前hash数据是否存在
//        QueryWrapper hashQueryWrapper = new QueryWrapper();
//        hashQueryWrapper.eq("qr_code", qrCodeList.get(3));
//        hashQueryWrapper.eq("version", qrCodeList.get(0));
//        TraceMdmQrCodeHash traceMdmQrCodeHash = traceMdmQrCodeHashService.getOne(hashQueryWrapper);
//        if (Objects.isNull(traceMdmQrCodeHash)) {
//            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008);
//        }
        QueryWrapper qrCodQueryWrapper = new QueryWrapper();
        qrCodQueryWrapper.eq("qr_code", qrCodeList.get(3));
        qrCodQueryWrapper.orderByDesc("id");
        //校验Completed Flag（多活行时取最新）
        List<TraceMdmQrCode> traceMdmQrCodes = traceMdmQrCodeService.getBaseMapper().selectList(qrCodQueryWrapper);
        if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
        }
        TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
        QueryWrapper productQueryWrapper = new QueryWrapper();
        productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
        TraceMdmProduct traceMdmProduct = traceMdmProductService.getOne(productQueryWrapper);
        //校验hash
        //hash值计算集合
//        GetHashDto getHashDto = new GetHashDto();
//        List<GetHashDto> getHashDtoList = new ArrayList<>();
//        getHashDto.setVersion(qrCodeList.get(0));
//        getHashDto.setSaleCountry(qrCodeList.get(2));
//        getHashDto.setQrCode(qrCodeList.get(3));
//        getHashDtoList.add(getHashDto);
//        ResponseResult hash1 = this.checkInAndOutService.getHash(getHashDtoList);
//        if (!hash1.isResult()) {
//            return hash1;
//        }
//        Map<String, String> md5StrMap = (Map<String, String>) hash1.getData();
//        String hash = traceMdmQrCodeHash.getHash().toUpperCase(Locale.ROOT);
//        log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-hash: " + hash);
//        if (org.apache.commons.lang3.StringUtils.isBlank(md5StrMap.get(hash))) {
//            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2010);
//        }
        List<String> qrList = new ArrayList<>();
        qrList.add(qrCodeList.get(3));
        //查看记录是否存在
        List<TraceTrans> TraceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
//        if (TraceTransList.isEmpty()) {
//            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2093);
//        }
//        List<TraceTrans> traceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_RETAILER);
//        if (!traceTransList.isEmpty()) {
//            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2094);
//        }
        TraceTrans traceTrans = TraceTransList.get(0);
//        //检验出库人与当前登录人是否匹配
//        if (!custCode.equalsIgnoreCase(traceTrans.getSapCustno())) {
//            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2100);
//        }

        // 判断当前条码是否在服务商退货列表里
        List<String> orderNoList = getSelectBindingDto.getOrderNoList();
        if(orderNoList==null||orderNoList.size()==0){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2107);
        }else{
            if(!orderNoList.contains(traceTrans.getOrderNo())){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2108);
            }
        }
        log.info("退货的订单号：" +traceTrans.getOrderNo());
        // 订单已退货数量
        Integer traceTransListByOrderNo = getTraceTransListByOrderNo(traceTrans.getOrderNo());
        log.info("退货的订单号对应的数量：" +traceTransListByOrderNo);
        // 订单总数
        Integer orderNum = getOrderNum(traceTrans.getOrderNo());
        if(traceTransListByOrderNo>=orderNum){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2106);
        }
        checkInAndOutVo.setOrderNo(traceTrans.getOrderNo());
        checkInAndOutVo.setQrCode(qrCodeList.get(3));
        checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
        checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
        checkInAndOutVo.setProdName(traceMdmProduct.getProdName());

        //checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
        checkInAndOutVo.setCompletelyQrCode(urlQrCode);

        //保存 扫码记录
        if(saveTransRedns(userCode,qrCodeList.get(3),barCode)){
            return new ResponseResult(checkInAndOutVo);
        }else{
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2105);
        }
    }
    @Override
    public ResponseResult singleScanNew(GetSelectBindingDto getSelectBindingDto) throws Exception {
        String custCode = UserUtil.getUserData().getCustomerInfo().getCustCode();
        String barCode = getSelectBindingDto.getBarCode();
        String urlQrCode = getSelectBindingDto.getQrCode();
        String userCode = UserUtil.getUserData().getUser().getCode();
        //服务商取消订单根据条形码带出信息
        if (org.apache.commons.lang3.StringUtils.isNotBlank(barCode)) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-barCode: " + barCode);
            //返回vo
            CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("bead_barcode", barCode);
            qrCodQueryWrapper.orderByDesc("id");
            List<TraceMdmQrCode> traceMdmQrCodes = traceMdmQrCodeService.getBaseMapper().selectList(qrCodQueryWrapper);
            if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2108);
            }
            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
            QueryWrapper productQueryWrapper = new QueryWrapper();
            productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
            TraceMdmProduct traceMdmProduct = traceMdmProductService.getOne(productQueryWrapper);
            //查看记录是否存在
            List<TraceTrans> TraceTransList = this.getTraceTransList(null, barCode, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            TraceTrans traceTrans = TraceTransList.get(0);
            checkInAndOutVo.setQrCode(traceMdmQrCode.getQrCode());
            checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
            checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
            checkInAndOutVo.setOrderNo(traceTrans.getOrderNo());
            // 判断当前条码是否在服务商退货列表里
            List<String> orderNoList = getSelectBindingDto.getOrderNoList();
            if(orderNoList==null||orderNoList.size()==0){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2107);
            }else{
                if(!orderNoList.contains(traceTrans.getOrderNo())){
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2108);
                }
            }
            log.info("退货的订单号：" +traceTrans.getOrderNo());
            // 订单已退货数量
            Integer traceTransListByOrderNo = getTraceTransListByOrderNo(traceTrans.getOrderNo());
            log.info("退货的订单号对应的数量：" +traceTransListByOrderNo);
            // 订单总数
            Integer orderNum = getOrderNum(traceTrans.getOrderNo());
            if(traceTransListByOrderNo>=orderNum){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2106);
            }
            //查询全量二维码信息
            QueryWrapper hashQueryWrapper = new QueryWrapper();
            hashQueryWrapper.eq("qr_code", traceMdmQrCode.getQrCode());
            TraceMdmQrCodeHash traceMdmQrCodeHash = traceMdmQrCodeHashService.getOne(hashQueryWrapper);
            checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());

            //保存 扫码记录
            if(saveTransRedns(userCode,urlQrCode,barCode)){
                return new ResponseResult(checkInAndOutVo);
            }else{
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2105);
            }
        }
        log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-barCode: " + urlQrCode);
        //服务商取消订单根据二维码带出信息
        if (!UrlUtils.getCheckUrl(urlQrCode)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        String qrCode = UrlUtils.TruncateUrlPage(urlQrCode);
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
        //开始校验二维码
        List<String> qrCodeList = Arrays.asList(qrCode.split("!"));
        if (qrCodeList.size() < 5) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        QueryWrapper qrCodQueryWrapper = new QueryWrapper();
        qrCodQueryWrapper.eq("qr_code", qrCodeList.get(3));
        qrCodQueryWrapper.orderByDesc("id");
        //校验Completed Flag（多活行时取最新）
        List<TraceMdmQrCode> traceMdmQrCodes = traceMdmQrCodeService.getBaseMapper().selectList(qrCodQueryWrapper);
        if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
        }
        TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
        QueryWrapper productQueryWrapper = new QueryWrapper();
        productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
        TraceMdmProduct traceMdmProduct = traceMdmProductService.getOne(productQueryWrapper);
        List<String> qrList = new ArrayList<>();
        qrList.add(qrCodeList.get(3));
        //查看记录是否存在
        List<TraceTrans> TraceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
        log.info("==####断点日志-singleScanNew，qrList:{},transType:{},userTypr:{},TraceTransList:{}", JsonUtil.toJSONString(qrList),Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC,JsonUtil.toJSONString(TraceTransList));
        TraceTrans traceTrans = TraceTransList.get(0);
        // 判断当前条码是否在服务商退货列表里
        List<String> orderNoList = getSelectBindingDto.getOrderNoList();
        if(orderNoList==null||orderNoList.size()==0){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2107);
        }else{
            if(!orderNoList.contains(traceTrans.getOrderNo())){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2108);
            }
        }
        log.info("退货的订单号：" +traceTrans.getOrderNo());
        // 订单已退货数量
        Integer traceTransListByOrderNo = getTraceTransListByOrderNo(traceTrans.getOrderNo());
        log.info("退货的订单号对应的数量：" +traceTransListByOrderNo);
        // 订单总数
        Integer orderNum = getOrderNum(traceTrans.getOrderNo());
        if(traceTransListByOrderNo>=orderNum){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2106);
        }
        checkInAndOutVo.setOrderNo(traceTrans.getOrderNo());
        checkInAndOutVo.setQrCode(qrCodeList.get(3));
        checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
        checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
        checkInAndOutVo.setProdName(traceMdmProduct.getProdName());

        checkInAndOutVo.setCompletelyQrCode(urlQrCode);

        //保存 扫码记录
        if(saveTransRedns(userCode,qrCodeList.get(3),barCode)){
            return new ResponseResult(checkInAndOutVo);
        }else{
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2105);
        }
    }

    public Integer getOrderNum(String orderNo){
        QueryWrapper<RtmOrderMasterData> qw = new QueryWrapper();
//        qw.eq("order_status", Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
//        qw.eq("source", Constant.SOURCE.WAREHOUSE_LINK);
//        qw.in("second_level_order_status",Arrays.asList(Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled));
//        qw.eq("order_issue_type", Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE);
        qw.eq("order_no", orderNo);
        qw.eq("is_deleted", 0);
        List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataMapper.selectList(qw);
        Integer orderNum=0;
        if(rtmOrderMasterData.size()>0){
            for (RtmOrderMasterData rtmOrderMasterDatum : rtmOrderMasterData) {
                orderNum=orderNum+Integer.parseInt(rtmOrderMasterDatum.getOrderNum()==null?"0":rtmOrderMasterDatum.getOrderNum());
            }
        }
        return orderNum;
    }

    @Override
    @Transactional
    public ResponseResult tailCancellationOfOrderSingle(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto) throws Exception {
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String usetName = UserUtil.getUserData().getUser().getCode();
        if (getSpCancellationOfOrderSingleDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        //校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.getFilter(getSpCancellationOfOrderSingleDto.getList());
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.USER_CDC, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(getSpCancellationOfOrderSingleDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }
        //批量校验
        Map<String, String> map = getSpCancellationOfOrderSingleDto.getList().stream().collect(Collectors.toMap(x -> x.getQrCode(), x -> x.getBarCode()));
        ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES,Constant.TRANSTYPE.OUT);
        if (!checkInAndOut1.isResult()) {
            return checkInAndOut1;
        }




        OrderStatusForm rtmtoparm = new OrderStatusForm();
        rtmtoparm.setChannel(1); List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
        List<String> qrList = checkInAndOutVoList.stream().map(x -> x.getQrCode()).collect(Collectors.toList());
        //查看记录是否存在
        List<TraceTrans> TraceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
        if (TraceTransList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-TraceTransList.isEmpty(): is null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095);
        }
        List<TraceTrans> errorList = TraceTransList.stream().filter(item -> !qrList.contains(item.getQrCode())).collect(Collectors.toList());
        if(!errorList.isEmpty()){
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-errorList.isEmpty() is not null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095,errorList);
        }
        checkInAndOutVoList.forEach(x->{
            QueryWrapper traceTransQueryWrapper = new QueryWrapper();
            traceTransQueryWrapper.eq("qr_code", x.getQrCode());
            traceTransQueryWrapper.eq("bead_barcode", x.getBarCode());
            traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
            traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.DRAFT);
            TraceTrans one = traceTransService.getOne(traceTransQueryWrapper);
            if(!Objects.isNull(one)){
                //添加退货记录
                one.setTransType(Constant.TRANSTYPE.RETURN);
                one.setUpdatedTime(new Date());
                traceTransService.updateById(one);

                QueryWrapper traceout = new QueryWrapper();
                traceout.eq("qr_code", x.getQrCode());
                traceout.eq("bead_barcode", x.getBarCode());
                traceout.eq("cust_type", Constant.USER_TYPE.USER_CDC);
                traceout.eq("trans_type", Constant.TRANSTYPE.OUT);
                //删除出库记录
                this.traceTransService.remove(traceout);
                // 绑定关系删除
                List<TraceMdmQrCode> list = traceMdmQrCodeService.list(new QueryWrapper<TraceMdmQrCode>().lambda().eq(TraceMdmQrCode::getBeadBarcode, x.getBarCode()));
                if(list.size()>0){
                    TraceMdmQrCode traceMdmQrCode = list.get(0);
                    traceMdmQrCodeService.removeById(traceMdmQrCode.getId());
                }
            }
        });

        List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataMapper.selectList(new LambdaQueryWrapper<RtmOrderMasterData>()
                .eq(RtmOrderMasterData::getOrderNo, getSpCancellationOfOrderSingleDto.getOrderNo()));
        Assert.isTrue(rtmOrderMasterData.size()>0, "不存在该订单。");
        rtmOrderMasterData.get(0).setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO); //状态未确认
        rtmOrderMasterData.get(0).setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
        rtmOrderMasterData.get(0).setUpdatedTime(new Date());
        rtmOrderMasterDataMapper.updateById(rtmOrderMasterData.get(0));
        rtmtoparm.setOrderNo(Arrays.asList(getSpCancellationOfOrderSingleDto.getOrderNo()));
        rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
        if (Constant.RTMORDERTYPE.RTMORDERTYPEJD.equalsIgnoreCase(rtmOrderMasterData.get(0).getOrderType())
                || Constant.RTMORDERTYPE.RTMORDERTYPEJD_POP.equalsIgnoreCase(rtmOrderMasterData.get(0).getOrderType())
                || Constant.RTMORDERTYPE.RTMORDERTYPETM.equalsIgnoreCase(rtmOrderMasterData.get(0).getOrderType())
                || Constant.RTMORDERTYPE.RTM_TM_CAR.equalsIgnoreCase(rtmOrderMasterData.get(0).getOrderType())) {
            tailInteractiveService.toRtmJD(rtmtoparm);
        } else {
            tailInteractiveService.toRtm(rtmtoparm);
        }
        return new ResponseResult();
    }

    @Override
    @Transactional
    public Boolean tailCancelToFail(TailReturnForm form) {
        //同步RTM
        OrderStatusForm rtmtoparm = new OrderStatusForm();
        rtmtoparm.setChannel(1);
        rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
        rtmtoparm.setOrderNo(Arrays.asList(form.getOrderNo()));
        rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed);
        tailInteractiveService.toRtm(rtmtoparm);

        List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataMapper.selectList(new LambdaQueryWrapper<RtmOrderMasterData>()
                .eq(RtmOrderMasterData::getOrderNo, form.getOrderNo())
                .eq(RtmOrderMasterData::getIsDeleted, 0));
        Assert.isTrue(rtmOrderMasterData.size()>0, "不存在该订单。");
        rtmOrderMasterData.get(0).setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX); //状态未确认
        rtmOrderMasterData.get(0).setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed);
        rtmOrderMasterData.get(0).setUpdatedTime(new Date());
        rtmOrderMasterDataMapper.updateById(rtmOrderMasterData.get(0));

        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.eq("order_no", form.getOrderNo());
        traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
        traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.DRAFT);
        TraceTrans one = traceTransService.getOne(traceTransQueryWrapper);
        if(!Objects.isNull(one)){
            traceTransService.remove(traceTransQueryWrapper);
        }
        return true;
    }


    @Transactional
    public Boolean saveTransRedns(String usetName,String QrCode,String BarCode){
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        if (!StringUtils.isEmpty(QrCode)){
            traceTransQueryWrapper.eq("qr_code", QrCode);
        }
        if (!StringUtils.isEmpty(BarCode)){
            traceTransQueryWrapper.eq("bead_barcode", BarCode);
        }
        traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
        traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
        TraceTrans one = traceTransService.getOne(traceTransQueryWrapper);
        if(!Objects.isNull(one)){
            //添加扫描记录
            TraceTrans traceTransBean = new TraceTrans();
            traceTransBean.setQrCode(one.getQrCode());
            traceTransBean.setSapCustno(one.getSapCustno());
            traceTransBean.setCustName(one.getCustName());
            traceTransBean.setCustType(Constant.USER_TYPE.USER_CDC);
            traceTransBean.setTransType(Constant.TRANSTYPE.DRAFT);
            traceTransBean.setTimeStamp(DateUtil.getDate());
            traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTransBean.setCreatedTime(new Date());
            traceTransBean.setCreatedBy(usetName);
            traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTransBean.setCustomerGpsId(one.getCustomerGpsId());
            traceTransBean.setVersion(0);
            traceTransBean.setBeadBarcode(one.getBeadBarcode());
            traceTransBean.setGyDoNumber(one.getGyDoNumber());
            traceTransBean.setSkuCode(one.getSkuCode());
            traceTransBean.setLinkType(one.getLinkType());
            traceTransBean.setOrderNo(one.getOrderNo());
            TraceTrans traceTrans = traceTransService.getBaseMapper().selectOne(new LambdaQueryWrapper<TraceTrans>()
                    .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                    .eq(TraceTrans::getQrCode, one.getQrCode())
                    .eq(TraceTrans::getBeadBarcode,one.getBeadBarcode())
                    .eq(TraceTrans::getOrderNo, one.getOrderNo()));
            log.info("获取扫码结果："+traceTrans);
            if (StringUtils.isEmpty(traceTrans)){
                traceTransService.getBaseMapper().insert(traceTransBean);
                return  true;
            }
//            else {
//                traceTransBean.setTransId(traceTrans.getTransId());
//                traceTransService.getBaseMapper().updateById(traceTransBean);
//            }
        }
        return false;
    }



    /**
     * 查询仓库id是否属于sp
     *
     * @param customerGpsId
     * @return
     */
    public ResponseResult getGpsBean(Integer customerGpsId, Integer customerInfoId) {
        ResponseResult baseCustomerGpsById = userInfoService.getBaseCustomerGpsById(customerGpsId);
        if (!baseCustomerGpsById.getCode().equals(BusinessCode.CODE_OK)) {
            return baseCustomerGpsById;
        }
        if (Objects.isNull(baseCustomerGpsById.getData())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2019);
        }
        BaseCustomerGps gpsBean = JSON.parseObject(JSON.toJSONString(baseCustomerGpsById.getData()), BaseCustomerGps.class);
        if (!gpsBean.getCustId().equals(customerInfoId)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2020);
        }
        return new ResponseResult(gpsBean);
    }
    /**
     * 查看sp身份
     *
     * @return
     */
    public ResponseResult getCustomerInfo(String sapCustno, String custType, String custName) {
        ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByCustCode(sapCustno);
        if (!customerInfoByCustCode.getCode().equals(BusinessCode.CODE_OK)) {
            return customerInfoByCustCode;
        }
        if (Objects.isNull(customerInfoByCustCode.getData())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2014);
        }
        CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByCustCode.getData()), CustomerInfo.class);
        if (!custType.equalsIgnoreCase(customerInfo.getCustType())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2017);
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(custName)) {
            if (!customerInfo.getCustName().equals(custName)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2022);
            }
        }
        return new ResponseResult(customerInfo);
    }

    /**
     * 查看traceTrans是否存在记录
     *
     * @param barcodeList
     * @param barcode
     * @param transType
     * @param custType
     * @return
     */
    public List<TraceTrans> getTraceTransList(List<String> barcodeList, String barcode, String transType, String custType) {
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        if (!Objects.isNull(barcode)) {
            traceTransQueryWrapper.eq("bead_barcode", barcode);
        } else {
            traceTransQueryWrapper.in("bead_barcode", barcodeList);
        }
        traceTransQueryWrapper.eq("trans_type", transType);
        traceTransQueryWrapper.eq("cust_type", custType);
        return this.traceTransService.list(traceTransQueryWrapper);
    }
    /**
     * 查询退货总条数
     * @return
     */
    public Integer getTraceTransListByOrderNo(String orderNo) {
        //已扫总计
        Integer integer = traceTransService.getBaseMapper().selectCount(new LambdaQueryWrapper<TraceTrans>()
                .eq(TraceTrans::getOrderNo, orderNo)
                .in(TraceTrans::getTransType, Arrays.asList(Constant.TRANSTYPE.DRAFT,Constant.TRANSTYPE.RETURN))
                .eq(TraceTrans::getIsDeleted, Constant.IS_DELETED.NOT_DELETED));
        return integer;
    }


    /**
     * 查看traceTrans是否存在记录
     *
     * @param
     * @param
     * @param transType
     * @param custType
     * @return
     */
    public List<TraceTrans> getTraceTransListByQrCode(List<String> qrCodeList, String transType, String custType) {

        /*QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.in("qr_code", qrCodeList);
        if(org.apache.commons.lang3.StringUtils.isNotBlank(transType)){
            traceTransQueryWrapper.eq("trans_type", transType);
        }
        if(org.apache.commons.lang3.StringUtils.isNotBlank(custType)){
            traceTransQueryWrapper.eq("cust_type", custType);
        }*/

        //sql换一种写法，使用WITH(nolock)防止锁表
        log.info("==####getTraceTransListByQrCode-断点日志-2，qrCodeList:{},transType:{},custType:{}", com.winchannel.traceability.business.util.JsonUtil.toJSONString(qrCodeList), transType, custType);
        return traceTransMapper.getTraceTransListByQrCode(qrCodeList, transType, custType);
    }

    /**
     * 校验当前二维码条形码是否有重复
     *
     * @param list
     * @return
     */
    public  ResponseResult getFilter(List<QrCodeDto> list) {
        //通过Stream流 获得元素出现频率的 Map，键为元素，值为元素出现的次数  过滤出元素出现次数大于 1 (重复元素)的 entry  然后 获得 entry 的键(重复元素)对应的 Stream 最后转为List
        List<String> qrlist = list.stream().collect(Collectors.toMap(qr -> qr.getQrCode(), e -> 1, Integer::sum)).entrySet().stream().filter(qr -> qr.getValue() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
        List<String> brlist = list.stream().collect(Collectors.toMap(br -> br.getBarCode(), e -> 1, Integer::sum)).entrySet().stream().filter(br -> br.getValue() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
        if (qrlist.isEmpty() && brlist.isEmpty()) {
            return new ResponseResult();
        }
        Map map = new HashMap();
        map.put("qrCode", qrlist);
        map.put("barCode", brlist);
        return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2027, map);
    }

    /**
     * pc端未提交列表退单成功接口
     * 由于后台出库因此这里不校验仓库和用户信息，这里用户信息保存为当前后台登陆用户
     * @param getSpCancellationOfOrderDto
     * @return
     */
    @Override
    @Transactional
    public ResponseResult waitingCancelOrderToCancelSuccess(PcWaitingCancelOrderDto getSpCancellationOfOrderDto) {
        log.info("pc端未提交列表退单成功接口传入的参数为：{}",getSpCancellationOfOrderDto);
        String usetName = null;
        try {
            usetName = UserUtil.getUserData().getUser().getCode();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
        RtmOrderMasterData rtmOrderMasterData1 = rtmOrderMasterDataMapper.selectOne(new LambdaQueryWrapper<RtmOrderMasterData>()
                .eq(RtmOrderMasterData::getOrderNo, getSpCancellationOfOrderDto.getOrderNo())
                .eq(RtmOrderMasterData::getIsDeleted, 0));
        if (Objects.isNull(rtmOrderMasterData1)) {
            log.info("waitingCancelOrderToCancelSuccess-getRtmOrderMasterData1: is  null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
        }
       /* // 二级订单状态为16的时候也不能点击
        if(Objects.equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_succeeded,rtmOrderMasterData1.getSecondLevelOrderStatus())){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2111);
        }*/
        // 校验订单状态
        List<String> orderStatusList = Arrays.asList(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded);
        if(!Objects.equals(Constant.RTMORDERSTATUS.RTMORDERTYPESIX,rtmOrderMasterData1.getOrderStatus()) || !orderStatusList.contains(rtmOrderMasterData1.getSecondLevelOrderStatus())){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2112);
        }
        if (Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE.equals(rtmOrderMasterData1.getOrderIssueType())) {
            QueryWrapper traceTransQueryWrapper = new QueryWrapper();
            traceTransQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
            List<TraceTrans> traceTransList = this.traceTransService.list(traceTransQueryWrapper);
            if (traceTransList.isEmpty()) {
                log.info("waitingCancelOrderToCancelSuccess-traceTransList.isEmpty(): is  null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
            }
            //无出库记录
            traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
            traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
            List<TraceTrans> tList = this.traceTransService.list(traceTransQueryWrapper);
            if (tList.isEmpty()) {
                log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrder-tList.isEmpty(): is  null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095);
            }
            //添加记录
            String finalUsetName = usetName;
            tList.forEach(x -> {
                TraceTrans traceTransBean = new TraceTrans();
                traceTransBean.setQrCode(x.getQrCode());
                traceTransBean.setSapCustno(x.getSapCustno());
                traceTransBean.setCustName(x.getCustName());
                traceTransBean.setCustType(Constant.USER_TYPE.USER_CDC);
                traceTransBean.setTransType(Constant.TRANSTYPE.RETURN);
                traceTransBean.setTimeStamp(DateUtil.getDate());
                traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
                traceTransBean.setCreatedTime(new Date());
                traceTransBean.setCreatedBy(finalUsetName);
                traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                traceTransBean.setCustomerGpsId(x.getCustomerGpsId());
                traceTransBean.setVersion(0);
                traceTransBean.setBeadBarcode(x.getBeadBarcode());
                traceTransBean.setGyDoNumber(x.getGyDoNumber());
                traceTransBean.setSkuCode(x.getSkuCode());
                traceTransBean.setLinkType(x.getLinkType());
                traceTransBean.setOrderNo(getSpCancellationOfOrderDto.getOrderNo());
                traceTransService.save(traceTransBean);
            });
            //删除出库记录
            this.traceTransService.remove(traceTransQueryWrapper);
            //如果订单二级状态为22 根据需求删除草稿状态记录
            if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled.equals(rtmOrderMasterData1.getSecondLevelOrderStatus())){
                traceTransQueryWrapper = new QueryWrapper();
                traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
                traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.DRAFT);
                traceTransQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
                //删除出库记录
                this.traceTransService.remove(traceTransQueryWrapper);
            }
        }
        QueryWrapper qrQueryWrapper = new QueryWrapper();
        qrQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
        RtmOrderMasterData rtmOrderMasterData = new RtmOrderMasterData();
        rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
        rtmOrderMasterData.setUpdatedTime(new Date());
        rtmOrderMasterDataMapper.update(rtmOrderMasterData, qrQueryWrapper);

        OrderStatusForm rtmtoparm = new OrderStatusForm();
        rtmtoparm.setChannel(1);
        rtmtoparm.setOrderNo(Arrays.asList(getSpCancellationOfOrderDto.getOrderNo()));
        rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
        tailInteractiveService.toRtm(rtmtoparm);

        return new ResponseResult();
    }

    /**
     * pc端广州rdc取消失败订单操作
     * @param form
     * @return
     */
    @Override
    @Transactional
    public Boolean waitingCancelOrderToCancelFail(TailReturnForm form) {
        log.info("pc端待取消订单执行取消失败操作传入的参数为：{}",form);
        //同步RTM
        OrderStatusForm rtmtoparm = new OrderStatusForm();
        rtmtoparm.setChannel(1);
        rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
        rtmtoparm.setOrderNo(Arrays.asList(form.getOrderNo()));
        rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed);
        tailInteractiveService.toRtm(rtmtoparm);

        List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataMapper.selectList(new LambdaQueryWrapper<RtmOrderMasterData>()
                .eq(RtmOrderMasterData::getOrderNo, form.getOrderNo())
                .eq(RtmOrderMasterData::getIsDeleted, 0));
        Assert.isTrue(rtmOrderMasterData.size()>0, "不存在该订单。");
        rtmOrderMasterData.get(0).setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX); //状态未确认
        rtmOrderMasterData.get(0).setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed);
        rtmOrderMasterData.get(0).setUpdatedTime(new Date());
        rtmOrderMasterDataMapper.updateById(rtmOrderMasterData.get(0));

        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.eq("order_no", form.getOrderNo());
        traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
        traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.DRAFT);
        TraceTrans one = traceTransService.getOne(traceTransQueryWrapper);
        if(!Objects.isNull(one)){
            traceTransService.remove(traceTransQueryWrapper);
        }
        return true;
    }

    /**
     * 售后退货逐条扫描
     * @param afterSaleScanDto
     * @return
     * @throws Exception
     */
    @Override
    @Transactional
    public ResponseResult afterSaleSingleScan(AfterSaleScanDto afterSaleScanDto) throws Exception {
        //1.入参校验
        if(afterSaleScanDto == null || (StringUtils.isEmpty(afterSaleScanDto.getQrCode()) && StringUtils.isEmpty(afterSaleScanDto.getBarCode()))
            || (!StringUtils.isEmpty(afterSaleScanDto.getQrCode()) && !StringUtils.isEmpty(afterSaleScanDto.getBarCode()))){
            log.error("==####售后退货逐条扫描：参数错误，afterSaleScanDto:{}",JsonUtil.toJSONString(afterSaleScanDto));
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2005);
        }
        //2.获取当前登录用户code
        String userCode = UserUtil.getUserData().getUser().getCode();
        Integer custId = UserUtil.getUserData().getUser().getCustId();
        //条形码
        String barCode = afterSaleScanDto.getBarCode();
        //二维码（长链接）
        String urlQrCode = afterSaleScanDto.getQrCode();
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();

        //3.根据条形码自动匹配订单
        if (!StringUtils.isEmpty(barCode)) {
            log.info("==####根据条形码自动匹配订单-barCode:{}",barCode);
            //3.1查询条形码是否和二维码绑定
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("bead_barcode", barCode);
            List<TraceMdmQrCode> traceMdmQrCodeList = traceMdmQrCodeService.list(qrCodQueryWrapper);
            if (CollectionUtils.isEmpty(traceMdmQrCodeList)) {
                log.error("==####售后退货逐条扫描结果：条形码和二维码绑定关系不存在，afterSaleScanDto:{}",JsonUtil.toJSONString(afterSaleScanDto));
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2128);
            }

            //获取轮胎对应产品信息
//            QueryWrapper productQueryWrapper = new QueryWrapper();
//            productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
//            TraceMdmProduct traceMdmProduct = traceMdmProductService.getOne(productQueryWrapper);

            //3.2查看出库记录是否存在
            List<TraceTrans> traceTransList = this.getTraceTransList(null, barCode, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            if(CollectionUtils.isEmpty(traceTransList) || StringUtils.isEmpty(traceTransList.get(0).getOrderNo())){
                log.error("==####售后退货逐条扫描结果：出库记录不存在，afterSaleScanDto:{}",JsonUtil.toJSONString(afterSaleScanDto));
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2128);
            }
            TraceTrans traceTrans = traceTransList.get(0);
//            checkInAndOutVo.setQrCode(traceMdmQrCode.getQrCode());
//            checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
//            checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
//            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
//            checkInAndOutVo.setOrderNo(traceTrans.getOrderNo());

            //3.3权限控制 获取当前登录仓库code集合
            if(!StringUtils.isEmpty(custId) && !StringUtils.isEmpty(traceTrans.getCreatedBy())){
                List<String> custCodeList = rtmOrderMasterDataMapper.getUserCodeById(custId);
                log.info("==####售后退货逐条扫描，根据custId:{}，获取到的custCodeList:{}",custId,JsonUtil.toJSONString(custCodeList));
                if(CollectionUtils.isNotEmpty(custCodeList) && !custCodeList.contains(traceTrans.getCreatedBy())){
                    log.error("==####售后退货逐条扫描结果：该轮胎不是当前仓库出库的，afterSaleScanDto:{}",JsonUtil.toJSONString(afterSaleScanDto));
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2131);
                }
            }

            //3.4判断该条码对应订单 是否是待取消订单（非售后退货订单）
            /**
             * 京东、天猫二期订单：确认收货后才能通过扫码枪进行售后退货
             * 天猫养车订单：只能通过售后退货进行退货，逐条退货不展示天猫养车退货订单（不区分订单状态）
             */
            RtmOrderMasterData rtmOrderMasterData = rtmOrderMasterDataMapper.selectOne(new LambdaQueryWrapper<RtmOrderMasterData>()
                    .eq(RtmOrderMasterData::getOrderNo, traceTrans.getOrderNo())
                    .eq(RtmOrderMasterData::getIsDeleted, 0));
            if(rtmOrderMasterData == null || (!Constant.RTMORDERSTATUS.RTMORDERTYPESEVEN.equals(rtmOrderMasterData.getOrderStatus()) && !rtmOrderMasterData.getOrderNo().substring(0, 1).equalsIgnoreCase("Y"))){
                log.error("==####售后退货逐条扫描结果：RTM订单主数据不存在，或该订单不属于售后退货订单，rtmOrderMasterData:{}",JsonUtil.toJSONString(rtmOrderMasterData));
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2128);
            }
            if(Constant.RTMORDERSTATUS.RTMORDERTYPETWO.equals(rtmOrderMasterData.getOrderStatus())){
                log.error("==####售后退货逐条扫描结果：该轮胎对应订单已取消，rtmOrderMasterData:{}",JsonUtil.toJSONString(rtmOrderMasterData));
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2130);
            }

            log.info("==####售后退货，条形码barCode:{},对应订单号:{}",barCode,traceTrans.getOrderNo());

            //3.5已扫描数量是否大于订单轮胎总数
            // 订单已退货数量（已扫总数量）
            List<String> list = Arrays.asList(Constant.TRANSTYPE.DRAFT, Constant.TRANSTYPE.RETURN);
            Integer returnScanCount = getAfterSaleTraceTransList(traceTrans.getOrderNo(),Constant.REFUNDTRACE_OPTYPE.REFUND_4,list);
            // 订单总数
            Integer orderNum = getOrderNum(traceTrans.getOrderNo());
            log.info("==####售后退货逐条扫描,订单号orderNo:{},已扫/退货数量returnScanCount:{},订单轮胎总数orderNum:{}",traceTrans.getOrderNo(),returnScanCount,orderNum);
            if(returnScanCount >= orderNum){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2106);
            }
            //3.6查询全量二维码信息
            QueryWrapper hashQueryWrapper = new QueryWrapper();
            hashQueryWrapper.eq("qr_code", traceMdmQrCodeList.get(0).getQrCode());
            TraceMdmQrCodeHash traceMdmQrCodeHash = traceMdmQrCodeHashService.getOne(hashQueryWrapper);
            checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());

            //3.7保存 扫码记录
            Boolean aBoolean = this.saveAfterSaleTrans(userCode, urlQrCode, barCode, Constant.REFUNDTRACE_OPTYPE.REFUND_4,traceTrans.getOrderNo());
            if(aBoolean){
                return ResponseResult.seccess();
            }else{
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2129);
            }
        }

        //4.根据二维码来自动匹配订单
        if(!StringUtils.isEmpty(urlQrCode)){
            log.info("==####根据二维码来自动匹配订单-urlQrCode:{}",urlQrCode);
            //4.1二维码格式校验
            if (!UrlUtils.getCheckUrl(urlQrCode)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
            }
            String qrCode = UrlUtils.TruncateUrlPage(urlQrCode);
            //开始校验二维码
            List<String> qrCodeList = Arrays.asList(qrCode.split("!"));
            if (qrCodeList.size() < 5) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
            }

            //4.2查询条形码是否和二维码绑定
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("qr_code", qrCodeList.get(3));
            //校验Completed Flag
            List<TraceMdmQrCode> traceMdmQrCodeList = traceMdmQrCodeService.list(qrCodQueryWrapper);
            if (CollectionUtils.isEmpty(traceMdmQrCodeList)) {
                log.error("==####售后退货逐条扫描结果：条形码和二维码绑定关系不存在，afterSaleScanDto:{}",JsonUtil.toJSONString(afterSaleScanDto));
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2128);
            }

            //获取轮胎对应产品信息
//            QueryWrapper productQueryWrapper = new QueryWrapper();
//            productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
//            TraceMdmProduct traceMdmProduct = traceMdmProductService.getOne(productQueryWrapper);

            //4.3查看出库记录是否存在
            List<String> qrList = new ArrayList<>();
            qrList.add(qrCodeList.get(3));
            List<TraceTrans> traceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            if(CollectionUtils.isEmpty(traceTransList) || StringUtils.isEmpty(traceTransList.get(0).getOrderNo())){
                log.error("==####售后退货逐条扫描结果：出库记录不存在，afterSaleScanDto:{}",JsonUtil.toJSONString(afterSaleScanDto));
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2128);
            }

            TraceTrans traceTrans = traceTransList.get(0);
//            checkInAndOutVo.setQrCode(qrCodeList.get(3));
//            checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
//            checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
//            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
//            checkInAndOutVo.setOrderNo(traceTrans.getOrderNo());
//            checkInAndOutVo.setCompletelyQrCode(urlQrCode);

            //3.4权限控制 获取当前登录仓库code集合
            if(!StringUtils.isEmpty(custId) && !StringUtils.isEmpty(traceTrans.getCreatedBy())){
                List<String> custCodeList = rtmOrderMasterDataMapper.getUserCodeById(custId);
                log.info("==####售后退货逐条扫描，根据custId:{}，获取到的custCodeList:{}",custId,JsonUtil.toJSONString(custCodeList));
                if(CollectionUtils.isNotEmpty(custCodeList) && !custCodeList.contains(traceTrans.getCreatedBy())){
                    log.error("==####售后退货逐条扫描结果：该轮胎不是当前仓库出库的，afterSaleScanDto:{}",JsonUtil.toJSONString(afterSaleScanDto));
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2131);
                }
            }

            //4.5判断该条码对应订单 是否是待取消订单（非售后退货订单）
            RtmOrderMasterData rtmOrderMasterData = rtmOrderMasterDataMapper.selectOne(new LambdaQueryWrapper<RtmOrderMasterData>()
                    .eq(RtmOrderMasterData::getOrderNo, traceTrans.getOrderNo())
                    .eq(RtmOrderMasterData::getIsDeleted, 0));
            if(rtmOrderMasterData == null || (!Constant.RTMORDERSTATUS.RTMORDERTYPESEVEN.equals(rtmOrderMasterData.getOrderStatus()) && !rtmOrderMasterData.getOrderNo().substring(0, 1).equalsIgnoreCase("Y"))){
                log.error("==####售后退货逐条扫描结果：RTM订单主数据不存在，或该订单不属于售后退货订单，rtmOrderMasterData:{}",JsonUtil.toJSONString(rtmOrderMasterData));
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2128);
            }
            if(Constant.RTMORDERSTATUS.RTMORDERTYPETWO.equals(rtmOrderMasterData.getOrderStatus())){
                log.error("==####售后退货逐条扫描结果：该轮胎对应订单已取消，rtmOrderMasterData:{}",JsonUtil.toJSONString(rtmOrderMasterData));
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2130);
            }

            log.info("==####售后退货，二维码qrCode:{},对应订单号:{}",qrCodeList.get(3),traceTrans.getOrderNo());

            //4.6已扫描数量是否大于订单轮胎总数
            // 订单已退货数量（已扫总数量）
            List<String> list = Arrays.asList(Constant.TRANSTYPE.DRAFT, Constant.TRANSTYPE.RETURN);
            Integer returnScanCount = getAfterSaleTraceTransList(traceTrans.getOrderNo(),Constant.REFUNDTRACE_OPTYPE.REFUND_4,list);
            // 订单总数
            Integer orderNum = getOrderNum(traceTrans.getOrderNo());
            log.info("==####售后退货逐条扫描,订单号orderNo:{},已扫/退货数量returnScanCount:{},订单轮胎总数orderNum:{}",traceTrans.getOrderNo(),returnScanCount,orderNum);
            if(returnScanCount >= orderNum){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2106);
            }

            //4.7 保存 扫码记录
            Boolean aBoolean = this.saveAfterSaleTrans(userCode, qrCodeList.get(3), barCode, Constant.REFUNDTRACE_OPTYPE.REFUND_4,traceTrans.getOrderNo());
            if(aBoolean){
                return ResponseResult.seccess();
            }else{
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2129);
            }
        }
        return ResponseResult.seccess();
    }

    /**
     * 退货列表查询
     * @param afterSaleReturnDto
     * @return
     */
    @Override
    public ResponseResult getAfterSaleSingleScanList(AfterSaleReturnDto afterSaleReturnDto) throws JsonProcessingException {
        List<TailListVo> resultList = new ArrayList<>();
        List<String> custCodeList = new ArrayList<>();
        //1.入参校验
        if(afterSaleReturnDto == null || StringUtils.isEmpty(afterSaleReturnDto.getRefundTraceOptType())){
            log.error("==####售后退货列表查询：参数错误，afterSaleReturnDto:{}",JsonUtil.toJSONString(afterSaleReturnDto));
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2005);
        }

        //2.获取当前登录用户custId
        Integer custId = UserUtil.getUserData().getUser().getCustId();
        if(!StringUtils.isEmpty(custId)){
            custCodeList = rtmOrderMasterDataMapper.getUserCodeById(custId);
            log.info("==####退货列表查询，根据custId:{}，获取到的custCodeList:{}",custId,JsonUtil.toJSONString(custCodeList));
        }

        //3.列表数据查询
        if(Constant.REFUNDTRACE_OPTYPE.REFUND_4.equals(afterSaleReturnDto.getRefundTraceOptType()) && CollectionUtils.isNotEmpty(custCodeList)){
            List<TraceTrans> transList = new ArrayList<>();
            if(StringUtils.isEmpty(afterSaleReturnDto.getOrderNo())){
                transList = traceTransService.getBaseMapper().selectList(new LambdaQueryWrapper<TraceTrans>()
                        .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                        .eq(TraceTrans::getIsDeleted, Constant.IS_DELETED.NOT_DELETED)
                        .eq(TraceTrans::getRefundTraceOptype, afterSaleReturnDto.getRefundTraceOptType())
                        .in(TraceTrans::getCreatedBy,custCodeList));
            }else{
                transList = traceTransService.getBaseMapper().selectList(new LambdaQueryWrapper<TraceTrans>()
                        .eq(TraceTrans::getOrderNo, afterSaleReturnDto.getOrderNo())
                        .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                        .eq(TraceTrans::getIsDeleted, Constant.IS_DELETED.NOT_DELETED)
                        .eq(TraceTrans::getRefundTraceOptype, afterSaleReturnDto.getRefundTraceOptType())
                        .in(TraceTrans::getCreatedBy,custCodeList));
            }
            if(transList.size()>0){
                resultList = BeanUtil.copyList(transList, TailListVo.class);
                resultList.forEach(rl->{
                    //查询全量二维码信息
                    QueryWrapper hashQueryWrapper = new QueryWrapper();
                    hashQueryWrapper.eq("qr_code", rl.getQrCode());
                    TraceMdmQrCodeHash traceMdmQrCodeHash = traceMdmQrCodeHashService.getOne(hashQueryWrapper);
                    rl.setLongQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
                });
            }
        }
        return ResponseResult.seccess(resultList);
    }

    /**
     * 仓库售后批量退货
     * @param cdcAfterSaleBatchOrderReturnDto
     * @return
     * @throws Exception
     */
    @Override
    @Transactional
    public ResponseResult cdcAfterSaleBatchOrderReturn(CdcAfterSaleBatchOrderReturnDto cdcAfterSaleBatchOrderReturnDto) throws Exception {
        List<AfterSalerQrCodeDto> returnDtoList = cdcAfterSaleBatchOrderReturnDto.getList();
        Integer customerGpsId = cdcAfterSaleBatchOrderReturnDto.getCustomerGpsId();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        //1.入参校验
        if(CollectionUtils.isEmpty(returnDtoList)){
            log.info("==####仓库售后批量退货，无待售后退货轮胎，returnDtoList:{}",JsonUtil.toJSONString(returnDtoList));
            return ResponseResult.seccess();
        }
        //2.校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.getAfterSaleFilter(returnDtoList);
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //3.查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.USER_CDC, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //4.询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(customerGpsId, customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }

        //5.遍历校验、退货
        for(AfterSalerQrCodeDto afterSalerQrCodeDto : returnDtoList){
            Map<String,String> map = new HashMap<>();
            map.put(afterSalerQrCodeDto.getQrCode(),afterSalerQrCodeDto.getBarCode());
            //5.1条码、二维码数据格式校验
            ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES,Constant.TRANSTYPE.OUT);
            if (!checkInAndOut1.isResult()) {
                return checkInAndOut1;
            }
            List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
            List<String> qrList = checkInAndOutVoList.stream().map(x -> x.getQrCode()).collect(Collectors.toList());
            //5.2查看记录是否存在
            List<TraceTrans> TraceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            if (TraceTransList.isEmpty()) {
                log.error("==####仓库售后批量退货，条码二维码对应无出库记录，map:{}",JsonUtil.toJSONString(map));
                continue;
            }
            //5.3数据处理 退货记录生成
            checkInAndOutVoList.forEach(x->{
                QueryWrapper traceTransQueryWrapper = new QueryWrapper();
                traceTransQueryWrapper.eq("qr_code", x.getQrCode());
                traceTransQueryWrapper.eq("bead_barcode", x.getBarCode());
                traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
                traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.DRAFT);
                traceTransQueryWrapper.eq("refund_trace_optype", Constant.REFUNDTRACE_OPTYPE.REFUND_4);
                TraceTrans one = traceTransService.getOne(traceTransQueryWrapper);
                if(!Objects.isNull(one)){
                    //添加退货记录
                    one.setTransType(Constant.TRANSTYPE.RETURN);
                    one.setUpdatedTime(new Date());
                    traceTransService.updateById(one);

                    QueryWrapper traceout = new QueryWrapper();
                    traceout.eq("qr_code", x.getQrCode());
                    traceout.eq("bead_barcode", x.getBarCode());
                    traceout.eq("cust_type", Constant.USER_TYPE.USER_CDC);
                    traceout.eq("trans_type", Constant.TRANSTYPE.OUT);
                    //删除出库记录
                    this.traceTransService.remove(traceout);
                    // 绑定关系删除
                    List<TraceMdmQrCode> list = traceMdmQrCodeService.list(new QueryWrapper<TraceMdmQrCode>().lambda().eq(TraceMdmQrCode::getBeadBarcode, x.getBarCode()));
                    if(list.size()>0){
                        TraceMdmQrCode traceMdmQrCode = list.get(0);
                        traceMdmQrCodeService.removeById(traceMdmQrCode.getId());
                    }
                }
            });

            //5.4校验主数据是否存在
            List<RtmOrderMasterData> rtmOrderMasterDataList = rtmOrderMasterDataMapper.selectList(new LambdaQueryWrapper<RtmOrderMasterData>()
                    .eq(RtmOrderMasterData::getOrderNo, afterSalerQrCodeDto.getOrderNo()));
            if(CollectionUtils.isEmpty(rtmOrderMasterDataList)){
                log.error("==####仓库售后批量退货，订单:{},对应主数据不存在",afterSalerQrCodeDto.getOrderNo());
                continue;
            }

            //5.5判断订单对应轮胎是否全部退货，天猫养车订单全部退货后，需同步取消状态至RTM，其他类型订单只需要修改主句鼠标状态即可
            RtmOrderMasterData rtmOrderMasterData = rtmOrderMasterDataList.get(0);
            //订单轮胎总数
            String orderNum = rtmOrderMasterData.getOrderNum();
            //已退轮胎数量
            Integer returnCount = getAfterSaleTraceTransList(afterSalerQrCodeDto.getOrderNo(), Constant.REFUNDTRACE_OPTYPE.REFUND_4, Arrays.asList(Constant.TRANSTYPE.RETURN));
            log.error("==####仓库售后批量退货，订单:{},轮胎总数:{},已退轮胎数量:{}",afterSalerQrCodeDto.getOrderNo(),orderNum,returnCount);
            if(orderNum.equals(ObjectUtil.toString(returnCount))){
                log.info("==####仓库售后批量退货，订单:{}，轮胎全退，开始后续操作！",afterSalerQrCodeDto.getOrderNo());
                //更新RtmOrderMasterData表
                rtmOrderMasterData.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO); //状态未确认
                rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                rtmOrderMasterData.setUpdatedTime(new Date());
                rtmOrderMasterDataMapper.updateById(rtmOrderMasterData);
                //天猫养车订单全部退货后，需同步取消状态至RTM
                if(Constant.RTMORDERTYPE.RTM_TM_CAR.equals(rtmOrderMasterData.getOrderType())){
                    OrderStatusForm rtmtoparm = new OrderStatusForm();
                    rtmtoparm.setChannel(1);
                    rtmtoparm.setOrderNo(Arrays.asList(afterSalerQrCodeDto.getOrderNo()));
                    rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                    rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                    tailInteractiveService.toRtmJD(rtmtoparm);
                }
            }
        }
        return ResponseResult.seccess();
    }

    /**
     * 删除售后退货扫码缓存
     * @param transId
     * @return
     */
    @Override
    public ResponseResult deleteCdcAfterSaleScanInfo(Integer transId) {
        traceTransService.getBaseMapper().delete(new LambdaQueryWrapper<TraceTrans>()
                .eq(TraceTrans::getTransId,transId)
                        .eq(TraceTrans::getTransType,Constant.TRANSTYPE.DRAFT)
                .eq(TraceTrans::getRefundTraceOptype,Constant.REFUNDTRACE_OPTYPE.REFUND_4));
        return ResponseResult.seccess();
    }


    /**
     * 售后退货 相关数据保存
     * @param usetName
     * @param QrCode
     * @param BarCode
     * @return
     */
    @Transactional
    public Boolean saveAfterSaleTrans(String usetName,String QrCode,String BarCode,String refundTraceOptType,String orderNo){
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        if (!StringUtils.isEmpty(QrCode)){
            traceTransQueryWrapper.eq("qr_code", QrCode);
        }
        if (!StringUtils.isEmpty(BarCode)){
            traceTransQueryWrapper.eq("bead_barcode", BarCode);
        }
        if (!StringUtils.isEmpty(orderNo)){
            traceTransQueryWrapper.eq("order_no", orderNo);
        }
        traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
        traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
        List<TraceTrans> traceTransList = traceTransService.list(traceTransQueryWrapper);
        if(CollectionUtils.isNotEmpty(traceTransList)){
            TraceTrans one = traceTransList.get(0);
            //添加扫描记录
            TraceTrans traceTransBean = new TraceTrans();
            traceTransBean.setQrCode(one.getQrCode());
            traceTransBean.setSapCustno(one.getSapCustno());
            traceTransBean.setCustName(one.getCustName());
            traceTransBean.setCustType(Constant.USER_TYPE.USER_CDC);
            traceTransBean.setTransType(Constant.TRANSTYPE.DRAFT);
            traceTransBean.setTimeStamp(DateUtil.getDate());
            traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTransBean.setCreatedTime(new Date());
            traceTransBean.setCreatedBy(usetName);
            traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTransBean.setCustomerGpsId(one.getCustomerGpsId());
            traceTransBean.setVersion(0);
            traceTransBean.setBeadBarcode(one.getBeadBarcode());
            traceTransBean.setGyDoNumber(one.getGyDoNumber());
            traceTransBean.setSkuCode(one.getSkuCode());
            traceTransBean.setLinkType(one.getLinkType());
            traceTransBean.setOrderNo(one.getOrderNo());
            //退货类型；4-售后退货
            traceTransBean.setRefundTraceOptype(refundTraceOptType);
            TraceTrans traceTrans = traceTransService.getBaseMapper().selectOne(new LambdaQueryWrapper<TraceTrans>()
                    .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                    .eq(TraceTrans::getQrCode, one.getQrCode())
                    .eq(TraceTrans::getBeadBarcode,one.getBeadBarcode())
                    .eq(TraceTrans::getOrderNo, one.getOrderNo())
                    .eq(TraceTrans::getRefundTraceOptype, refundTraceOptType));
            log.info("==####获取扫码结果,traceTrans:{}",JsonUtil.toJSONString(traceTrans));
            if (StringUtils.isEmpty(traceTrans)){
                traceTransService.getBaseMapper().insert(traceTransBean);
                return  true;
            }
        }
        return false;
    }

    /**
     * 获取售后退货-退货总数
     * @param orderNo
     * @param refundTraceOptType
     * @return
     */
    public Integer getAfterSaleTraceTransList(String orderNo,String refundTraceOptType,List<String> transTypeList) {
        //已扫总计
        Integer count = traceTransService.getBaseMapper().selectCount(new LambdaQueryWrapper<TraceTrans>()
                .eq(TraceTrans::getOrderNo, orderNo)
                .in(TraceTrans::getTransType, transTypeList)
                .eq(TraceTrans::getIsDeleted, Constant.IS_DELETED.NOT_DELETED)
                .eq(TraceTrans::getRefundTraceOptype, refundTraceOptType));
        return count == null ? 0: count;
    }

    public static void main(String[] args) {
        String qrCode = UrlUtils.TruncateUrlPage("https://qr.goodyear.com.cn/qr?q=01!10!CHN!meZBFbACYfqXzNJXruftvd!53BB1");
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
        //开始校验二维码
        List<String> qrCodeList = Arrays.asList(qrCode.split("!"));
        List<String> qrList = new ArrayList<>();
        qrList.add(qrCodeList.get(3));
        System.out.println(qrList);
    }

    /**
     * 校验当前二维码条形码是否有重复
     *
     * @param list
     * @return
     */
    public  ResponseResult getAfterSaleFilter(List<AfterSalerQrCodeDto> list) {
        //通过Stream流 获得元素出现频率的 Map，键为元素，值为元素出现的次数  过滤出元素出现次数大于 1 (重复元素)的 entry  然后 获得 entry 的键(重复元素)对应的 Stream 最后转为List
        List<String> qrlist = list.stream().collect(Collectors.toMap(qr -> qr.getQrCode(), e -> 1, Integer::sum)).entrySet().stream().filter(qr -> qr.getValue() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
        List<String> brlist = list.stream().collect(Collectors.toMap(br -> br.getBarCode(), e -> 1, Integer::sum)).entrySet().stream().filter(br -> br.getValue() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
        if (qrlist.isEmpty() && brlist.isEmpty()) {
            return new ResponseResult();
        }
        Map map = new HashMap();
        map.put("qrCode", qrlist);
        map.put("barCode", brlist);
        return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2027, map);
    }

}
