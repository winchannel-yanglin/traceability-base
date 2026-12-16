package com.winchannel.traceability.business.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.business.mapper.TraceMdmQrCodeMapper;
import com.winchannel.traceability.business.mapper.TraceOrderOutPushLogMapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.AlibabaExcelUtils;
import com.winchannel.traceability.business.util.DateUtil;
import com.winchannel.traceability.business.util.RequestHolder;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.base.model.Base;
import com.winchannel.traceability.commons.domain.checkinandout.vo.CheckInAndOutVo;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.domain.traceability.vo.GetSpecialOrderDnCodeListVo;
import com.winchannel.traceability.commons.domain.upload.vo.RtmOrderMasterDataExport;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import net.sf.cglib.beans.BeanCopier;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SpecialOrderQrCodeServiceImpl implements SpecialOrderQrCodeService {

    @Resource
    TraceMdmQrCodeService traceMdmQrCodeService;

    @Resource
    TraceTransService traceTransService;
    @Resource
    TraceMdmQrCodeMapper traceMdmQrCodeMapper;

    @Autowired
    CheckInAndOutService checkInAndOutService;

    @Autowired
    RtmOrderMasterDataService rtmOrderMasterDataService;

    @Autowired
    RtmOrderMasterDataDetailsService rtmOrderMasterDataDetailsService;

    @Autowired
    TailInteractiveService tailInteractiveService;

    @Resource
    UserInfoService userInfoService;

    @Autowired
    TraceOrderOutPushLogMapper traceOrderOutPushLogMapper;

    @Value("${httpClient.url}")
    public String httpClientUrl;


    @Override
    public ResponseResult getSpecialOrderDnCodeList(GetDnCodeListDto getDnCodeListDto) throws Exception {
        log.info("SpecialOrderQrCodeServiceImpl-getSpecialOrderDnCodeList 请求： " + getDnCodeListDto);
        GetSpecialOrderDnCodeListVo getSpecialOrderDnCodeListVo = new GetSpecialOrderDnCodeListVo();
        //查询订单信息
        QueryWrapper<RtmOrderMasterData> rtmOrderMasterDataQueryWrapper = new QueryWrapper<RtmOrderMasterData>();
        rtmOrderMasterDataQueryWrapper.in("gy_do_number", getDnCodeListDto.getDnCode());

        RtmOrderMasterData one = this.rtmOrderMasterDataService.getOne(rtmOrderMasterDataQueryWrapper);
        if(Objects.isNull(one)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
        }
        if (Constant.RTMORDERSTATUS.RTMORDERTYPESEVEN.equalsIgnoreCase(one.getOrderStatus()) ||
                Constant.RTMORDERSTATUS.RTMORDERTYPEELEVEN.equalsIgnoreCase(one.getOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered.equals(one.getSecondLevelOrderStatus())||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.true_received.equals(one.getSecondLevelOrderStatus())||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped.equals(one.getSecondLevelOrderStatus())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2109);
        }
        if ((Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled.equals(one.getSecondLevelOrderStatus())||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.cancelled_delivered.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_succeeded.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTMORDERSTATUS.RTMORDERTYPETWO.equalsIgnoreCase(one.getOrderStatus())) &&
               Constant.RTMORDERSTATUS.RTMORDERTYPESIX.equalsIgnoreCase(one.getOrderStatus()) ) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2110);
        }
        //查看当前运单是否出库
        QueryWrapper<TraceTrans> traceTransQueryWrapper = new QueryWrapper<TraceTrans>();
        traceTransQueryWrapper.in("gy_do_number", getDnCodeListDto.getDnCode());
        List<TraceTrans> traceTransList = this.traceTransService.list(traceTransQueryWrapper);
        if (!traceTransList.isEmpty()) {
            //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2030);
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2109);
        }
        if (!Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL.equals(one.getOrderType())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2103);
        }
        if (!Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected.equals(one.getSecondLevelOrderStatus())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2104);
        }
        //查询订单详情
        QueryWrapper<RtmOrderMasterDataDetails>  rtmOrderMasterDataDetailsQueryWrapper = new QueryWrapper();
        rtmOrderMasterDataDetailsQueryWrapper.in("order_no", one.getOrderNo());
        List<RtmOrderMasterDataDetails> rtmOrderMasterDataDetailsList = this.rtmOrderMasterDataDetailsService.list(rtmOrderMasterDataDetailsQueryWrapper);
        //组装数据
        getSpecialOrderDnCodeListVo.setGyDoNumber(one.getGyDoNumber());
        getSpecialOrderDnCodeListVo.setOrderNo(one.getOrderNo());
        getSpecialOrderDnCodeListVo.setList(rtmOrderMasterDataDetailsList);
        getSpecialOrderDnCodeListVo.setRelCode(one.getRelCode());
        return ResponseResult.seccess(getSpecialOrderDnCodeListVo);
    }
    @Override
    public ResponseResult getSpecialOrderDnCodeListNew(GetDnCodeListDto getDnCodeListDto) throws Exception {
        log.info("SpecialOrderQrCodeServiceImpl-getSpecialOrderDnCodeList 请求： " + getDnCodeListDto);
        GetSpecialOrderDnCodeListVo getSpecialOrderDnCodeListVo = new GetSpecialOrderDnCodeListVo();
        //查询订单信息
        QueryWrapper<RtmOrderMasterData> rtmOrderMasterDataQueryWrapper = new QueryWrapper<RtmOrderMasterData>();
        rtmOrderMasterDataQueryWrapper.in("gy_do_number", getDnCodeListDto.getDnCode());
        rtmOrderMasterDataQueryWrapper.eq("source",Constant.SOURCE.WAREHOUSE_LINK);
        RtmOrderMasterData one = this.rtmOrderMasterDataService.getOne(rtmOrderMasterDataQueryWrapper);
        if(Objects.isNull(one)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
        }
        if (Constant.RTMORDERSTATUS.RTMORDERTYPESEVEN.equalsIgnoreCase(one.getOrderStatus()) ||
                Constant.RTMORDERSTATUS.RTMORDERTYPEELEVEN.equalsIgnoreCase(one.getOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered.equals(one.getSecondLevelOrderStatus())||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.true_received.equals(one.getSecondLevelOrderStatus())||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped.equals(one.getSecondLevelOrderStatus())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2109);
        }
        if ((Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled.equals(one.getSecondLevelOrderStatus())||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.cancelled_delivered.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_succeeded.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTMORDERSTATUS.RTMORDERTYPETWO.equalsIgnoreCase(one.getOrderStatus())) &&
                Constant.RTMORDERSTATUS.RTMORDERTYPESIX.equalsIgnoreCase(one.getOrderStatus()) ) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2110);
        }
        //查看当前运单是否出库
        QueryWrapper<TraceTrans> traceTransQueryWrapper = new QueryWrapper<TraceTrans>();
        traceTransQueryWrapper.in("gy_do_number", getDnCodeListDto.getDnCode());
        List<TraceTrans> traceTransList = this.traceTransService.list(traceTransQueryWrapper);
        if (!traceTransList.isEmpty()) {
            //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2030);
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2109);
        }
        //增加京东订单和长尾订单
        if (!(Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL.equals(one.getOrderType()) || Constant.RTMORDERTYPE.RTMORDERTYPEJD.equals(one.getOrderType())
                || Constant.RTMORDERTYPE.RTMORDERTYPEJD_POP.equals(one.getOrderType())
                || Constant.RTMORDERTYPE.RTMORDERTYPETM.equals(one.getOrderType()) || Constant.RTMORDERTYPE.RTM_TM_CAR.equals(one.getOrderType()))) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2126);
        }
        if (!Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected.equals(one.getSecondLevelOrderStatus())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2104);
        }
        //查询订单详情
        QueryWrapper<RtmOrderMasterDataDetails>  rtmOrderMasterDataDetailsQueryWrapper = new QueryWrapper();
        rtmOrderMasterDataDetailsQueryWrapper.in("order_no", one.getOrderNo());
        List<RtmOrderMasterDataDetails> rtmOrderMasterDataDetailsList = this.rtmOrderMasterDataDetailsService.list(rtmOrderMasterDataDetailsQueryWrapper);
        //组装数据
        getSpecialOrderDnCodeListVo.setGyDoNumber(one.getGyDoNumber());
        getSpecialOrderDnCodeListVo.setOrderNo(one.getOrderNo());
        getSpecialOrderDnCodeListVo.setList(rtmOrderMasterDataDetailsList);
        getSpecialOrderDnCodeListVo.setRelCode(one.getRelCode());
        return ResponseResult.seccess(getSpecialOrderDnCodeListVo);
    }



    @Override
    @Transactional
    public ResponseResult getSpecialOrderCdcBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException {
        User user = UserUtil.getUserData().getUser();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String usetName = user.getCode();
        String userCustName = infoBean.getCustName();
        String userCustCode = infoBean.getCustCode();
        Map<String, String> map = new HashMap<>();
        if (getBindingTransDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        //校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.traceMdmQrCodeService.getFilter(getBindingTransDto.getList());
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //CDC校验
        if (StringUtils.isBlank(getBindingTransDto.getDnCode())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2021);
        }
        List<TraceMdmQrCode> traceMdmQrCodeList = new ArrayList<>();
        List<TraceTrans> traceTransList = new ArrayList();
        List<String> barcodeList = new ArrayList();
        List<String> qrcodeList = new ArrayList();
        getBindingTransDto.getList().stream().forEach(x -> {
            map.put(x.getQrCode(), x.getBarCode());
        });
        ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.YES, Constant.COMPLETEFLAG.COMPLETEFLAGNO,Constant.TRANSTYPE.OUT);
        if (!checkInAndOut1.isResult()) {
            return checkInAndOut1;
        }

        CustomerInfo customerInfoParent= new CustomerInfo();
        ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByCustCode(getBindingTransDto.getRelCode());
        if (customerInfoByCustCode.getCode().equals(BusinessCode.CODE_OK)&& customerInfoByCustCode.getData()!=null) {
            CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByCustCode.getData()), CustomerInfo.class);
            if(customerInfo!=null){
                ResponseResult customerInfoByParent = userInfoService.getCustomerInfoByCustCode(customerInfo.getParentCode());
                if (customerInfoByParent.getCode().equals(BusinessCode.CODE_OK)&& customerInfoByParent.getData()!=null) {
                    customerInfoParent = JSON.parseObject(JSON.toJSONString(customerInfoByParent.getData()), CustomerInfo.class);
                }

            }
        }
        String spName=customerInfoParent==null?null:customerInfoParent.getCustCode();
        String spCode=customerInfoParent==null?null:customerInfoParent.getCustName();

        List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
        checkInAndOutVoList.forEach(x -> {

            //绑定关系表
            TraceMdmQrCode traceMdmQrCode = new TraceMdmQrCode();
            traceMdmQrCode.setBeadBarcode(x.getBarCode());
            traceMdmQrCode.setQrCode(x.getQrCode());
            traceMdmQrCode.setReplacementQrCode(x.getQrCode());
            traceMdmQrCode.setGyDoNumber(getBindingTransDto.getDnCode());
            traceMdmQrCode.setTimestamp(String.valueOf(new Date().getTime()));
            traceMdmQrCode.setSpCode(spCode);
            traceMdmQrCode.setSpName(spName);
            traceMdmQrCode.setSource(Constant.SOURCE.WAREHOUSE_LINK);
            traceMdmQrCode.setCreatedBy(usetName);
            traceMdmQrCode.setSkuCode(x.getSkuCode());
            traceMdmQrCode.setSapMaterialNumber(x.getSkuCode());
            traceMdmQrCode.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
            traceMdmQrCode.setOrderCode(getBindingTransDto.getOrderNo());
            traceMdmQrCode.setSoldTo(getBindingTransDto.getRelCode());
            traceMdmQrCode.setRtmOrder(getBindingTransDto.getOrderNo());
            traceMdmQrCode.setRtmStatus(Constant.RTMSTATUS.Outbound);
            //添加记录
            TraceTrans traceTrans = new TraceTrans();
            traceTrans.setQrCode(x.getQrCode());
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setCustName(userCustName);
            traceTrans.setCustType(custType);
            traceTrans.setTransType(Constant.TRANSTYPE.OUT);
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setCreatedBy(usetName);
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTrans.setCustomerGpsId(getBindingTransDto.getCustomerGpsId());
            traceTrans.setVersion(0);
            traceTrans.setBeadBarcode(x.getBarCode());
            traceTrans.setGyDoNumber(getBindingTransDto.getDnCode());
            traceTrans.setSkuCode(x.getSkuCode());
            traceTrans.setLinkType(Constant.LINKTYPE.CDCBINDINGLINK);
            traceTrans.setOrderNo(getBindingTransDto.getOrderNo());
            barcodeList.add(x.getBarCode());
            qrcodeList.add(x.getQrCode());
            //绑定关系集合
            traceMdmQrCodeList.add(traceMdmQrCode);
            //添加记录集合
            traceTransList.add(traceTrans);
        });

        //同步RTM
        OrderStatusForm rtmtoparm = new OrderStatusForm();
        rtmtoparm.setChannel(1);
        rtmtoparm.setOrderNo(Arrays.asList(getBindingTransDto.getOrderNo()));
        rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
        rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
        this.tailInteractiveService.toRtm(rtmtoparm);


        //修改订单主表
        QueryWrapper<RtmOrderMasterData> rtmOrderMasterDataQueryWrapper = new QueryWrapper();
        rtmOrderMasterDataQueryWrapper.in("order_no", getBindingTransDto.getOrderNo());
        RtmOrderMasterData rtmOrderMasterData = new RtmOrderMasterData();
        rtmOrderMasterData.setOrderIssueType(Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE);
        rtmOrderMasterData.setOutFlag(Constant.ORDEROUTFLAG.ORDEROUTFLAGTWO);
        rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
        rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(new Date());
        rtmOrderMasterData.setOrderDeliveryTime(format);
        rtmOrderMasterDataService.update(rtmOrderMasterData,rtmOrderMasterDataQueryWrapper);

        //批量查询brCode/qrCode历史绑定关系
        List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.traceMdmQrCodeMapper.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
        if (!qrCodeListByQrCodeOrBrCode.isEmpty()) {
            log.info("SpecialOrderQrCodeServiceImpl-getSpecialOrderCdcBindingTrans 开始更新： " + qrCodeListByQrCodeOrBrCode);
            //历史绑定关系的brCode集合
            List<String> brCode = qrCodeListByQrCodeOrBrCode.stream().map(TraceMdmQrCode::getBeadBarcode).collect(Collectors.toList());
            //查询历史绑定关系的brCode是否有出库记录
            List<TraceTrans> traceTransBeanLists = this.traceMdmQrCodeService.getTraceTransList(brCode, null, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            if (!traceTransBeanLists.isEmpty()) {
                //对比有出库记录的brCode与当前操作的货单是否是一个
                List<String> brError = traceTransBeanLists.stream().filter(item -> !getBindingTransDto.getDnCode().equals(item.getGyDoNumber())).map(t -> t.getBeadBarcode()).collect(Collectors.toList());
                if (!brError.isEmpty()) {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2049, brError);
                }
            }
            QueryWrapper<TraceMdmQrCode> updateQw = new QueryWrapper();
            TraceMdmQrCode traceMdmQrCodeBean = new TraceMdmQrCode();
            traceMdmQrCodeBean.setOrderCode(getBindingTransDto.getOrderNo());
            traceMdmQrCodeBean.setRtmOrder(getBindingTransDto.getOrderNo());
            traceMdmQrCodeBean.setSpName(spName);
            traceMdmQrCodeBean.setSpCode(spCode);
            traceMdmQrCodeBean.setGyDoNumber(getBindingTransDto.getDnCode());
            traceMdmQrCodeBean.setSpCode(getBindingTransDto.getSpCode());
            traceMdmQrCodeBean.setSpName(getBindingTransDto.getSpName());
//            traceMdmQrCodeBean.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
//            traceMdmQrCodeBean.setTimestamp(String.valueOf(new Date().getTime()));
            updateQw.in("bead_barcode", brCode);
            this.traceMdmQrCodeService.update(traceMdmQrCodeBean, updateQw);
            //筛选出新增的记录
            List<TraceMdmQrCode> traceMdmQrCodeList_ = traceMdmQrCodeList.stream().filter(item -> !brCode.contains(item.getBeadBarcode())).collect(Collectors.toList());
            if (!traceMdmQrCodeList_.isEmpty()) {
                //绑定关系
                this.traceMdmQrCodeService.qrCodeInsertBatch(traceMdmQrCodeList_);
            }
            //筛选出新增的记录
            List<String> beadBarcodeList = traceTransBeanLists.stream().map(TraceTrans::getBeadBarcode).collect(Collectors.toList());
            List<TraceTrans> traceTransBeanList = traceTransList.stream().filter(item -> !beadBarcodeList.contains(item.getBeadBarcode())).collect(Collectors.toList());
            if (traceTransBeanList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2051);
            }
            //添加记录
            this.traceTransService.insertBatch(traceTransBeanList);
            return new ResponseResult();
        }
        //绑定关系
        this.traceMdmQrCodeService.qrCodeInsertBatch(traceMdmQrCodeList);
        //添加记录
        this.traceTransService.insertBatch(traceTransList);
        return new ResponseResult();
    }

    @Override
    @Transactional
    public ResponseResult getSpecialOrderCdcBindingTransNew(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException {
        User user = UserUtil.getUserData().getUser();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String usetName = user.getCode();
        String userCustName = infoBean.getCustName();
        String userCustCode = infoBean.getCustCode();
        Map<String, String> map = new HashMap<>();
        if (getBindingTransDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        //校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.traceMdmQrCodeService.getFilter(getBindingTransDto.getList());
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //CDC校验
        if (StringUtils.isBlank(getBindingTransDto.getDnCode())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2021);
        }

        List<TraceMdmQrCode> traceMdmQrCodeList = new ArrayList<>();
        List<TraceTrans> traceTransList = new ArrayList();
        List<String> barcodeList = new ArrayList();
        List<String> qrcodeList = new ArrayList();
        getBindingTransDto.getList().stream().forEach(x -> {
            map.put(x.getQrCode(), x.getBarCode());
        });
        ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.YES, Constant.COMPLETEFLAG.COMPLETEFLAGNO,Constant.TRANSTYPE.OUT);
        if (!checkInAndOut1.isResult()) {
            return checkInAndOut1;
        }
        CustomerInfo customerInfoParent= new CustomerInfo();
        ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByCustCode(getBindingTransDto.getRelCode());
        if (customerInfoByCustCode.getCode().equals(BusinessCode.CODE_OK)&& customerInfoByCustCode.getData()!=null) {
            CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByCustCode.getData()), CustomerInfo.class);
            if(customerInfo!=null){
                ResponseResult customerInfoByParent = userInfoService.getCustomerInfoByCustCode(customerInfo.getParentCode());
                if (customerInfoByParent.getCode().equals(BusinessCode.CODE_OK)&& customerInfoByParent.getData()!=null) {
                    customerInfoParent = JSON.parseObject(JSON.toJSONString(customerInfoByParent.getData()), CustomerInfo.class);
                }

            }
        }
        String spName=customerInfoParent==null?null:customerInfoParent.getCustCode();
        String spCode=customerInfoParent==null?null:customerInfoParent.getCustName();

        //查询订单信息判断订单类型
        String orderType = null;

        QueryWrapper<RtmOrderMasterData> queryWrapper = new QueryWrapper();
        queryWrapper.in("order_no", getBindingTransDto.getOrderNo());
        List<RtmOrderMasterData> masterDataList = rtmOrderMasterDataService.list(queryWrapper);
        if(!CollectionUtils.isEmpty(masterDataList)){
            log.info("getSpecialOrderCdcBindingTransNew   masterDataList :{}",masterDataList);
            RtmOrderMasterData rtmOrderMaster = masterDataList.get(0);
            orderType = rtmOrderMaster.getOrderType();
            if(Constant.RTMORDERTYPE.RTMORDERTYPEJD.equalsIgnoreCase(orderType)
                    ||Constant.RTMORDERTYPE.RTMORDERTYPEJD_POP.equalsIgnoreCase(orderType)
                    || Constant.RTMORDERTYPE.RTMORDERTYPETM.equalsIgnoreCase(orderType)
                || Constant.RTMORDERTYPE.RTM_TM_CAR.equalsIgnoreCase(orderType)){
                String orderStatus = rtmOrderMaster.getOrderStatus();
                if(Constant.RTMORDERSTATUS.RTMORDERTYPETWO.equalsIgnoreCase(orderStatus)){
                    //删除出库、缓存记录
                    traceTransService.getBaseMapper().delete(Wrappers.<TraceTrans>lambdaQuery().eq(TraceTrans::getGyDoNumber,getBindingTransDto.getDnCode()));
                    return new ResponseResult<>(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2127);
                }
                String jdRelCode = masterDataList.get(0).getRelCode();
                String jdRelCodeName = masterDataList.get(0).getRelName();
                Integer orderNum = masterDataList.get(0).getOrderNum()!= null ? Integer.valueOf(masterDataList.get(0).getOrderNum())  :0;
                Integer scanOrderNum = 0;
                List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
                for (CheckInAndOutVo x : checkInAndOutVoList) {
                    //绑定关系表
                    TraceMdmQrCode traceMdmQrCode = new TraceMdmQrCode();
                    traceMdmQrCode.setBeadBarcode(x.getBarCode());
                    traceMdmQrCode.setQrCode(x.getQrCode());
                    traceMdmQrCode.setReplacementQrCode(x.getQrCode());
                    traceMdmQrCode.setGyDoNumber(getBindingTransDto.getDnCode());
                    traceMdmQrCode.setTimestamp(String.valueOf(new Date().getTime()));
                    traceMdmQrCode.setSpCode(spCode);
                    traceMdmQrCode.setSpName(spName);
                    traceMdmQrCode.setSource(Constant.SOURCE.WAREHOUSE_LINK);
                    traceMdmQrCode.setCreatedBy(usetName);
                    traceMdmQrCode.setSkuCode(x.getSkuCode());
                    traceMdmQrCode.setSapMaterialNumber(x.getSkuCode());
                    traceMdmQrCode.setOrderType(orderType);
                    // 京东类型直接赋值订单中的门店code和名称
                    traceMdmQrCode.setSpCode(jdRelCode);
                    traceMdmQrCode.setSpName(jdRelCodeName);
                    traceMdmQrCode.setOrderCode(getBindingTransDto.getOrderNo());
                    traceMdmQrCode.setSoldTo(getBindingTransDto.getRelCode());
                    traceMdmQrCode.setRtmOrder(getBindingTransDto.getOrderNo());
                    traceMdmQrCode.setRtmStatus(Constant.RTMSTATUS.Outbound);
                    //添加记录
                    TraceTrans traceTrans = new TraceTrans();
                    traceTrans.setQrCode(x.getQrCode());
                    traceTrans.setSapCustno(userCustCode);
                    traceTrans.setCustName(userCustName);
                    traceTrans.setCustType(custType);
                    traceTrans.setTransType(Constant.TRANSTYPE.OUT);
                    traceTrans.setTimeStamp(DateUtil.getDate());
                    traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
                    traceTrans.setCreatedTime(new Date());
                    traceTrans.setCreatedBy(usetName);
                    traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                    traceTrans.setCustomerGpsId(getBindingTransDto.getCustomerGpsId());
                    traceTrans.setVersion(0);
                    traceTrans.setBeadBarcode(x.getBarCode());
                    traceTrans.setGyDoNumber(getBindingTransDto.getDnCode());
                    traceTrans.setSkuCode(x.getSkuCode());
                    traceTrans.setLinkType(Constant.LINKTYPE.CDCBINDINGLINK);
                    traceTrans.setOrderNo(getBindingTransDto.getOrderNo());
                    barcodeList.add(x.getBarCode());
                    qrcodeList.add(x.getQrCode());
                    //绑定关系集合
                    traceMdmQrCodeList.add(traceMdmQrCode);
                    //添加记录集合
                    traceTransList.add(traceTrans);
                }

                //批量查询brCode/qrCode历史绑定关系
                List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.traceMdmQrCodeMapper.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
                if (!qrCodeListByQrCodeOrBrCode.isEmpty()) {
                    log.info("SpecialOrderQrCodeServiceImpl-getSpecialOrderCdcBindingTrans 开始更新： " + qrCodeListByQrCodeOrBrCode);
                    //历史绑定关系的brCode集合
                    List<String> brCode = qrCodeListByQrCodeOrBrCode.stream().map(TraceMdmQrCode::getBeadBarcode).collect(Collectors.toList());
                    //查询历史绑定关系的brCode是否有出库记录
                    List<TraceTrans> traceTransBeanLists = this.traceMdmQrCodeService.getTraceTransList(brCode, null, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
                    if (!traceTransBeanLists.isEmpty()) {
                        //京东获取出库的数量
                        List<TraceTrans> distinctTraceTransOutList =   traceTransBeanLists.stream().collect(
                                Collectors.collectingAndThen(
                                        Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(a -> a.getBeadBarcode()))),
                                        ArrayList::new
                                )
                        );
                        List<CheckInAndOutVo> notSaveBearCodeList = checkInAndOutVoList.stream()
                                .filter(item -> !(distinctTraceTransOutList.stream().map(e -> e.getBeadBarcode()).collect(Collectors.toList()).contains(item.getBarCode()))
                                ).collect(Collectors.toList());
                        scanOrderNum = notSaveBearCodeList.size() + distinctTraceTransOutList.size();

                        //对比有出库记录的brCode与当前操作的货单是否是一个
                        List<String> brError = traceTransBeanLists.stream().filter(item -> !getBindingTransDto.getDnCode().equals(item.getGyDoNumber())).map(t -> t.getBeadBarcode()).collect(Collectors.toList());
                        if (!brError.isEmpty()) {
                            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2049, brError);
                        }
                    }else{
                        scanOrderNum = checkInAndOutVoList.size();
                    }
                    QueryWrapper<TraceMdmQrCode> updateQw = new QueryWrapper();
                    TraceMdmQrCode traceMdmQrCodeBean = new TraceMdmQrCode();
                    traceMdmQrCodeBean.setOrderCode(getBindingTransDto.getOrderNo());
                    traceMdmQrCodeBean.setRtmOrder(getBindingTransDto.getOrderNo());
                    traceMdmQrCodeBean.setGyDoNumber(getBindingTransDto.getDnCode());
                    traceMdmQrCodeBean.setSpCode(getBindingTransDto.getSpCode());
                    traceMdmQrCodeBean.setSpName(getBindingTransDto.getSpName());
                    // 京东类型直接赋值订单中的门店code和名称
                    traceMdmQrCodeBean.setSpCode(jdRelCode);
                    traceMdmQrCodeBean.setSpName(jdRelCodeName);
                    traceMdmQrCodeBean.setOrderType(orderType);
                    traceMdmQrCodeBean.setTimestamp(String.valueOf(new Date().getTime()));
                    traceMdmQrCodeBean.setUpdatedTime(new Date());
                    updateQw.in("bead_barcode", brCode);
                    this.traceMdmQrCodeService.update(traceMdmQrCodeBean, updateQw);
                    //筛选出新增的记录
                    List<TraceMdmQrCode> traceMdmQrCodeList_ = traceMdmQrCodeList.stream().filter(item -> !brCode.contains(item.getBeadBarcode())).collect(Collectors.toList());
                    if (!traceMdmQrCodeList_.isEmpty()) {
                        //绑定关系
                        this.traceMdmQrCodeService.qrCodeInsertBatch(traceMdmQrCodeList_);
                    }
                    //筛选出新增的记录
                    List<String> beadBarcodeList = traceTransBeanLists.stream().map(TraceTrans::getBeadBarcode).collect(Collectors.toList());
                    List<TraceTrans> traceTransBeanList = traceTransList.stream().filter(item -> !beadBarcodeList.contains(item.getBeadBarcode())).collect(Collectors.toList());
                    if (traceTransBeanList.isEmpty()) {
                        return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2051);
                    }
                    //添加记录
                    this.traceTransService.insertBatch(traceTransBeanList);
                }else{
                    scanOrderNum = checkInAndOutVoList.size();
                    //绑定关系
                    this.traceMdmQrCodeService.qrCodeInsertBatch(traceMdmQrCodeList);
                    //添加记录
                    this.traceTransService.insertBatch(traceTransList);

                }
                //判断京东订单数量是否已经完成，完成100%则同步到rt中
                log.info("jd scanOrderNum :{},orderNum:{}",scanOrderNum,orderNum);
                if(scanOrderNum>= orderNum){

                    //保存出库完成待推送记录
                    try{
                        List<TraceOrderOutPushLog> outPushLogList = new ArrayList<>();
                        TraceOrderOutPushLog traceOrderOutPushLog = traceOrderOutPushLogMapper.queryTraceOrderOutPushLogByOrder(getBindingTransDto.getOrderNo(),Constant.TRANSTYPE.OUT);
                        if(traceOrderOutPushLog == null){
                            outPushLogList.add(convertOutPushLog(getBindingTransDto.getOrderNo(),getcurrentDateStr()));
                        }
                        if(!CollectionUtils.isEmpty(outPushLogList)){
                            traceOrderOutPushLogMapper.insertBatch(outPushLogList);
                            log.info("==####getSpecialOrderBindingQrCode-第三方订单出库完成待推送记录保存成功，size:{}",outPushLogList.size());
                        }
                    }catch (Exception e){
                        e.printStackTrace();
                        log.error("==####getSpecialOrderBindingQrCode-保存第三方订单出库完成待推送记录失敗，msg:"+e.getMessage(),e);
                    }

                    //同步RTM
                    OrderStatusForm rtmtoparm = new OrderStatusForm();
                    rtmtoparm.setChannel(1);
                    rtmtoparm.setOrderNo(Arrays.asList(getBindingTransDto.getOrderNo()));
                    rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
                    rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
                    rtmtoparm.setSubmitShipGoodsDate(getcurrentDateStr());
                    this.tailInteractiveService.toRtmJD(rtmtoparm);
                }else{
                    log.info("jd scanOrderNum :{},orderNum:{}",scanOrderNum,orderNum);
                }
                //修改订单主表
                QueryWrapper<RtmOrderMasterData> rtmOrderMasterDataQueryWrapper = new QueryWrapper();
                rtmOrderMasterDataQueryWrapper.in("order_no", getBindingTransDto.getOrderNo());
                RtmOrderMasterData rtmOrderMasterData = new RtmOrderMasterData();
                rtmOrderMasterData.setOrderIssueType(Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE);
                rtmOrderMasterData.setOutFlag(Constant.ORDEROUTFLAG.ORDEROUTFLAGTWO);
                rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
                rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
                String strDateFormat = "yyyy-MM-dd";
                SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
                String format = sdf.format(new Date());
                rtmOrderMasterData.setOrderDeliveryTime(format);
                rtmOrderMasterDataService.update(rtmOrderMasterData,rtmOrderMasterDataQueryWrapper);
                return new ResponseResult<>();
            }else{
                String jdRelCode = masterDataList.get(0).getRelCode();
                String jdRelCodeName = masterDataList.get(0).getRelName();
                List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
                checkInAndOutVoList.forEach(x -> {

                    //绑定关系表
                    TraceMdmQrCode traceMdmQrCode = new TraceMdmQrCode();
                    traceMdmQrCode.setBeadBarcode(x.getBarCode());
                    traceMdmQrCode.setQrCode(x.getQrCode());
                    traceMdmQrCode.setReplacementQrCode(x.getQrCode());
                    traceMdmQrCode.setGyDoNumber(getBindingTransDto.getDnCode());
                    traceMdmQrCode.setTimestamp(String.valueOf(new Date().getTime()));
                    traceMdmQrCode.setSpCode(spCode);
                    traceMdmQrCode.setSpName(spName);

                    traceMdmQrCode.setSpCode(jdRelCode);
                    traceMdmQrCode.setSpName(jdRelCodeName);
                    traceMdmQrCode.setSource(Constant.SOURCE.WAREHOUSE_LINK);
                    traceMdmQrCode.setCreatedBy(usetName);
                    traceMdmQrCode.setSkuCode(x.getSkuCode());
                    traceMdmQrCode.setSapMaterialNumber(x.getSkuCode());
                    traceMdmQrCode.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
                    traceMdmQrCode.setOrderCode(getBindingTransDto.getOrderNo());
                    traceMdmQrCode.setSoldTo(getBindingTransDto.getRelCode());
                    traceMdmQrCode.setRtmOrder(getBindingTransDto.getOrderNo());
                    traceMdmQrCode.setRtmStatus(Constant.RTMSTATUS.Outbound);
                    //添加记录
                    TraceTrans traceTrans = new TraceTrans();
                    traceTrans.setQrCode(x.getQrCode());
                    traceTrans.setSapCustno(userCustCode);
                    traceTrans.setCustName(userCustName);
                    traceTrans.setCustType(custType);
                    traceTrans.setTransType(Constant.TRANSTYPE.OUT);
                    traceTrans.setTimeStamp(DateUtil.getDate());
                    traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
                    traceTrans.setCreatedTime(new Date());
                    traceTrans.setCreatedBy(usetName);
                    traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                    traceTrans.setCustomerGpsId(getBindingTransDto.getCustomerGpsId());
                    traceTrans.setVersion(0);
                    traceTrans.setBeadBarcode(x.getBarCode());
                    traceTrans.setGyDoNumber(getBindingTransDto.getDnCode());
                    traceTrans.setSkuCode(x.getSkuCode());
                    traceTrans.setLinkType(Constant.LINKTYPE.CDCBINDINGLINK);
                    traceTrans.setOrderNo(getBindingTransDto.getOrderNo());
                    barcodeList.add(x.getBarCode());
                    qrcodeList.add(x.getQrCode());
                    //绑定关系集合
                    traceMdmQrCodeList.add(traceMdmQrCode);
                    //添加记录集合
                    traceTransList.add(traceTrans);
                });

                //同步RTM
                OrderStatusForm rtmtoparm = new OrderStatusForm();
                rtmtoparm.setChannel(1);
                rtmtoparm.setOrderNo(Arrays.asList(getBindingTransDto.getOrderNo()));
                rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
                rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
                this.tailInteractiveService.toRtm(rtmtoparm);


                //修改订单主表
                QueryWrapper<RtmOrderMasterData> rtmOrderMasterDataQueryWrapper = new QueryWrapper();
                rtmOrderMasterDataQueryWrapper.in("order_no", getBindingTransDto.getOrderNo());
                RtmOrderMasterData rtmOrderMasterData = new RtmOrderMasterData();
                rtmOrderMasterData.setOrderIssueType(Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE);
                rtmOrderMasterData.setOutFlag(Constant.ORDEROUTFLAG.ORDEROUTFLAGTWO);
                rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
                rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
                String strDateFormat = "yyyy-MM-dd";
                SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
                String format = sdf.format(new Date());
                rtmOrderMasterData.setOrderDeliveryTime(format);
                rtmOrderMasterDataService.update(rtmOrderMasterData,rtmOrderMasterDataQueryWrapper);

                //批量查询brCode/qrCode历史绑定关系
                List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.traceMdmQrCodeMapper.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
                if (!qrCodeListByQrCodeOrBrCode.isEmpty()) {
                    log.info("SpecialOrderQrCodeServiceImpl-getSpecialOrderCdcBindingTrans 开始更新： " + qrCodeListByQrCodeOrBrCode);
                    //历史绑定关系的brCode集合
                    List<String> brCode = qrCodeListByQrCodeOrBrCode.stream().map(TraceMdmQrCode::getBeadBarcode).collect(Collectors.toList());
                    //查询历史绑定关系的brCode是否有出库记录
                    List<TraceTrans> traceTransBeanLists = this.traceMdmQrCodeService.getTraceTransList(brCode, null, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
                    if (!traceTransBeanLists.isEmpty()) {
                        //对比有出库记录的brCode与当前操作的货单是否是一个
                        List<String> brError = traceTransBeanLists.stream().filter(item -> !getBindingTransDto.getDnCode().equals(item.getGyDoNumber())).map(t -> t.getBeadBarcode()).collect(Collectors.toList());
                        if (!brError.isEmpty()) {
                            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2049, brError);
                        }
                    }
                    QueryWrapper<TraceMdmQrCode> updateQw = new QueryWrapper();
                    TraceMdmQrCode traceMdmQrCodeBean = new TraceMdmQrCode();
                    traceMdmQrCodeBean.setOrderCode(getBindingTransDto.getOrderNo());
                    traceMdmQrCodeBean.setRtmOrder(getBindingTransDto.getOrderNo());
                    traceMdmQrCodeBean.setSpName(spName);
                    traceMdmQrCodeBean.setSpCode(spCode);
                    traceMdmQrCodeBean.setSpCode(getBindingTransDto.getSpCode());
                    traceMdmQrCodeBean.setSpName(getBindingTransDto.getSpName());

                    traceMdmQrCodeBean.setSpCode(jdRelCode);
                    traceMdmQrCodeBean.setSpName(jdRelCodeName);
                    traceMdmQrCodeBean.setGyDoNumber(getBindingTransDto.getDnCode());

//            traceMdmQrCodeBean.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
//            traceMdmQrCodeBean.setTimestamp(String.valueOf(new Date().getTime()));
                    updateQw.in("bead_barcode", brCode);
                    this.traceMdmQrCodeService.update(traceMdmQrCodeBean, updateQw);
                    //筛选出新增的记录
                    List<TraceMdmQrCode> traceMdmQrCodeList_ = traceMdmQrCodeList.stream().filter(item -> !brCode.contains(item.getBeadBarcode())).collect(Collectors.toList());
                    if (!traceMdmQrCodeList_.isEmpty()) {
                        //绑定关系
                        this.traceMdmQrCodeService.qrCodeInsertBatch(traceMdmQrCodeList_);
                    }
                    //筛选出新增的记录
                    List<String> beadBarcodeList = traceTransBeanLists.stream().map(TraceTrans::getBeadBarcode).collect(Collectors.toList());
                    List<TraceTrans> traceTransBeanList = traceTransList.stream().filter(item -> !beadBarcodeList.contains(item.getBeadBarcode())).collect(Collectors.toList());
                    if (traceTransBeanList.isEmpty()) {
                        return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2051);
                    }
                    //添加记录
                    this.traceTransService.insertBatch(traceTransBeanList);
                    return new ResponseResult();
                }
                //绑定关系
                this.traceMdmQrCodeService.qrCodeInsertBatch(traceMdmQrCodeList);
                //添加记录
                this.traceTransService.insertBatch(traceTransList);
                return new ResponseResult();
            }

        }else{
            List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
            checkInAndOutVoList.forEach(x -> {

                //绑定关系表
                TraceMdmQrCode traceMdmQrCode = new TraceMdmQrCode();
                traceMdmQrCode.setBeadBarcode(x.getBarCode());
                traceMdmQrCode.setQrCode(x.getQrCode());
                traceMdmQrCode.setReplacementQrCode(x.getQrCode());
                traceMdmQrCode.setGyDoNumber(getBindingTransDto.getDnCode());
                traceMdmQrCode.setTimestamp(String.valueOf(new Date().getTime()));
                traceMdmQrCode.setSpCode(spCode);
                traceMdmQrCode.setSpName(spName);
                traceMdmQrCode.setSource(Constant.SOURCE.WAREHOUSE_LINK);
                traceMdmQrCode.setCreatedBy(usetName);
                traceMdmQrCode.setSkuCode(x.getSkuCode());
                traceMdmQrCode.setSapMaterialNumber(x.getSkuCode());
                traceMdmQrCode.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
                traceMdmQrCode.setOrderCode(getBindingTransDto.getOrderNo());
                traceMdmQrCode.setSoldTo(getBindingTransDto.getRelCode());
                traceMdmQrCode.setRtmOrder(getBindingTransDto.getOrderNo());
                traceMdmQrCode.setRtmStatus(Constant.RTMSTATUS.Outbound);
                //添加记录
                TraceTrans traceTrans = new TraceTrans();
                traceTrans.setQrCode(x.getQrCode());
                traceTrans.setSapCustno(userCustCode);
                traceTrans.setCustName(userCustName);
                traceTrans.setCustType(custType);
                traceTrans.setTransType(Constant.TRANSTYPE.OUT);
                traceTrans.setTimeStamp(DateUtil.getDate());
                traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
                traceTrans.setCreatedTime(new Date());
                traceTrans.setCreatedBy(usetName);
                traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                traceTrans.setCustomerGpsId(getBindingTransDto.getCustomerGpsId());
                traceTrans.setVersion(0);
                traceTrans.setBeadBarcode(x.getBarCode());
                traceTrans.setGyDoNumber(getBindingTransDto.getDnCode());
                traceTrans.setSkuCode(x.getSkuCode());
                traceTrans.setLinkType(Constant.LINKTYPE.CDCBINDINGLINK);
                traceTrans.setOrderNo(getBindingTransDto.getOrderNo());
                barcodeList.add(x.getBarCode());
                qrcodeList.add(x.getQrCode());
                //绑定关系集合
                traceMdmQrCodeList.add(traceMdmQrCode);
                //添加记录集合
                traceTransList.add(traceTrans);
            });

            //同步RTM
            OrderStatusForm rtmtoparm = new OrderStatusForm();
            rtmtoparm.setChannel(1);
            rtmtoparm.setOrderNo(Arrays.asList(getBindingTransDto.getOrderNo()));
            rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
            rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
            this.tailInteractiveService.toRtm(rtmtoparm);


            //修改订单主表
            QueryWrapper<RtmOrderMasterData> rtmOrderMasterDataQueryWrapper = new QueryWrapper();
            rtmOrderMasterDataQueryWrapper.in("order_no", getBindingTransDto.getOrderNo());
            RtmOrderMasterData rtmOrderMasterData = new RtmOrderMasterData();
            rtmOrderMasterData.setOrderIssueType(Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE);
            rtmOrderMasterData.setOutFlag(Constant.ORDEROUTFLAG.ORDEROUTFLAGTWO);
            rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
            rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
            String strDateFormat = "yyyy-MM-dd";
            SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
            String format = sdf.format(new Date());
            rtmOrderMasterData.setOrderDeliveryTime(format);
            rtmOrderMasterDataService.update(rtmOrderMasterData,rtmOrderMasterDataQueryWrapper);

            //批量查询brCode/qrCode历史绑定关系
            List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.traceMdmQrCodeMapper.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
            if (!qrCodeListByQrCodeOrBrCode.isEmpty()) {
                log.info("SpecialOrderQrCodeServiceImpl-getSpecialOrderCdcBindingTrans 开始更新： " + qrCodeListByQrCodeOrBrCode);
                //历史绑定关系的brCode集合
                List<String> brCode = qrCodeListByQrCodeOrBrCode.stream().map(TraceMdmQrCode::getBeadBarcode).collect(Collectors.toList());
                //查询历史绑定关系的brCode是否有出库记录
                List<TraceTrans> traceTransBeanLists = this.traceMdmQrCodeService.getTraceTransList(brCode, null, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
                if (!traceTransBeanLists.isEmpty()) {
                    //对比有出库记录的brCode与当前操作的货单是否是一个
                    List<String> brError = traceTransBeanLists.stream().filter(item -> !getBindingTransDto.getDnCode().equals(item.getGyDoNumber())).map(t -> t.getBeadBarcode()).collect(Collectors.toList());
                    if (!brError.isEmpty()) {
                        return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2049, brError);
                    }
                }
                QueryWrapper<TraceMdmQrCode> updateQw = new QueryWrapper();
                TraceMdmQrCode traceMdmQrCodeBean = new TraceMdmQrCode();
                traceMdmQrCodeBean.setOrderCode(getBindingTransDto.getOrderNo());
                traceMdmQrCodeBean.setRtmOrder(getBindingTransDto.getOrderNo());
                traceMdmQrCodeBean.setSpName(spName);
                traceMdmQrCodeBean.setSpCode(spCode);
                traceMdmQrCodeBean.setGyDoNumber(getBindingTransDto.getDnCode());
                traceMdmQrCodeBean.setSpCode(getBindingTransDto.getSpCode());
                traceMdmQrCodeBean.setSpName(getBindingTransDto.getSpName());
//            traceMdmQrCodeBean.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
//            traceMdmQrCodeBean.setTimestamp(String.valueOf(new Date().getTime()));
                updateQw.in("bead_barcode", brCode);
                this.traceMdmQrCodeService.update(traceMdmQrCodeBean, updateQw);
                //筛选出新增的记录
                List<TraceMdmQrCode> traceMdmQrCodeList_ = traceMdmQrCodeList.stream().filter(item -> !brCode.contains(item.getBeadBarcode())).collect(Collectors.toList());
                if (!traceMdmQrCodeList_.isEmpty()) {
                    //绑定关系
                    this.traceMdmQrCodeService.qrCodeInsertBatch(traceMdmQrCodeList_);
                }
                //筛选出新增的记录
                List<String> beadBarcodeList = traceTransBeanLists.stream().map(TraceTrans::getBeadBarcode).collect(Collectors.toList());
                List<TraceTrans> traceTransBeanList = traceTransList.stream().filter(item -> !beadBarcodeList.contains(item.getBeadBarcode())).collect(Collectors.toList());
                if (traceTransBeanList.isEmpty()) {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2051);
                }
                //添加记录
                this.traceTransService.insertBatch(traceTransBeanList);
                return new ResponseResult();
            }
            //绑定关系
            this.traceMdmQrCodeService.qrCodeInsertBatch(traceMdmQrCodeList);
            //添加记录
            this.traceTransService.insertBatch(traceTransList);
            return new ResponseResult();
        }

    }

    public String getcurrentDateStr() {

        //String转Date
        SimpleDateFormat simpleDateFormatString = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String newTime = null;
        try {
            Date time = new Date();
            newTime = simpleDateFormatString.format(time);
            System.out.println("转换以后的时间：：" + newTime);//Sun Feb 02 02:02:02 CST 2020
        } catch (Exception e) {
            e.printStackTrace();
        }
        return newTime;
    }

    @Override
    public ResponseResult selectRtmOrderMasterDataList(SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) throws JsonProcessingException {
        Integer pageNum = selectRtmOrderMasterDataList.getPageNum() == null ? 1 : selectRtmOrderMasterDataList.getPageNum();
        Integer pageSize = selectRtmOrderMasterDataList.getPageSize() == null ? 20 : selectRtmOrderMasterDataList.getPageSize();
        Page<RtmOrderMasterData> page = new Page(pageNum, pageSize);
        QueryWrapper<RtmOrderMasterData> qw = this.rtmOrderMasterDataQueryWrapper(selectRtmOrderMasterDataList);
        qw.notIn("order_type",Arrays.asList(Constant.RTMORDERTYPE.RTMORDERTYPETM,Constant.RTMORDERTYPE.RTM_TM_CAR));
        //扫码出库的数据（app）不加载
        qw.and(qwcon ->{
            qwcon.ne("order_issue_type",Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE)
                 .or()
                 .ne("out_flag",Constant.ORDEROUTFLAG.ORDEROUTFLAGTWO);
                }
        );
        Page<RtmOrderMasterData> RtmOrderMasterDataPage = this.rtmOrderMasterDataService.page(page, qw);
        List<RtmOrderMasterData> records = RtmOrderMasterDataPage.getRecords();
        for (RtmOrderMasterData record : records) {
            if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped.equals(record.getSecondLevelOrderStatus())) {
                record.setOrderStatus("已发货");
            }

            if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected.equals(record.getSecondLevelOrderStatus())) {
                record.setOrderStatus("已揽收");
            }
        }
        return ResponseResult.seccess(RtmOrderMasterDataPage);
    }

    @Override
    public ResponseResult selectRtmOrderMasterDataOne(SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) {
        QueryWrapper<RtmOrderMasterDataDetails> qw = new QueryWrapper();
        qw.eq("order_no",selectRtmOrderMasterDataList.getOrderNo());
        List<RtmOrderMasterDataDetails> list = rtmOrderMasterDataDetailsService.list(qw);
        return ResponseResult.seccess(list);
    }

    @Override
    public void downloadRtmOrderMasterData(SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) throws JsonProcessingException {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<RtmOrderMasterDataExport> exportList = new ArrayList<>();
        QueryWrapper<RtmOrderMasterData> qw = this.rtmOrderMasterDataQueryWrapper(selectRtmOrderMasterDataList);
        List<RtmOrderMasterData> rtmOrderMasterDataList = this.rtmOrderMasterDataService.list(qw);
        String fileName = "长尾出库查询导出" + "_" + format + ".xlsx";
        try {
            rtmOrderMasterDataList.stream().forEach(x -> {
                RtmOrderMasterDataExport rtmOrderMasterDataExport = new RtmOrderMasterDataExport();
                BeanCopier copier = BeanCopier.create(RtmOrderMasterData.class, RtmOrderMasterDataExport.class, false);
                copier.copy(x, rtmOrderMasterDataExport, null);
                    if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped.equals(x.getSecondLevelOrderStatus())) {
                        rtmOrderMasterDataExport.setOrderStatus("已发货");
                    }
                    if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected.equals(x.getSecondLevelOrderStatus())) {
                        rtmOrderMasterDataExport.setOrderStatus("已揽收");
                    }
                exportList.add(rtmOrderMasterDataExport);
            });
            log.info("=================downloadRtmOrderMasterData====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
            AlibabaExcelUtils.MergeExportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), RtmOrderMasterDataExport.class, exportList, fileName);
            log.info("=================downloadRtmOrderMasterData======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
        } catch (IOException e) {
            log.error("SpecialOrderQrCodeServiceImpl-downloadRtmOrderMasterData  error:" + e);
        }
    }

    @Override
    @Transactional
    public ResponseResult updateRtmOrderMasterData(SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) {
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(new Date());
        //查询订单信息
        QueryWrapper<RtmOrderMasterData> rtmOrderMasterDataQueryWrapper = new QueryWrapper();
        rtmOrderMasterDataQueryWrapper.in("order_no", selectRtmOrderMasterDataList.getOrderNo());
        RtmOrderMasterData one = this.rtmOrderMasterDataService.getOne(rtmOrderMasterDataQueryWrapper);
        if(Objects.isNull(one)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
        }
        if (Constant.RTMORDERSTATUS.RTMORDERTYPESEVEN.equalsIgnoreCase(one.getOrderStatus()) ||
                Constant.RTMORDERSTATUS.RTMORDERTYPEELEVEN.equalsIgnoreCase(one.getOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered.equals(one.getSecondLevelOrderStatus())||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.true_received.equals(one.getSecondLevelOrderStatus())||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped.equals(one.getSecondLevelOrderStatus())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2109);
        }
        if ((Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled.equals(one.getSecondLevelOrderStatus())||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.cancelled_delivered.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_failed.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTM_ORDER_TWO_LEVEL_STATUS.warehouse_return_succeeded.equals(one.getSecondLevelOrderStatus()) ||
                Constant.RTMORDERSTATUS.RTMORDERTYPETWO.equalsIgnoreCase(one.getOrderStatus())) &&
                Constant.RTMORDERSTATUS.RTMORDERTYPESIX.equalsIgnoreCase(one.getOrderStatus()) ) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2110);
        }
        if(Constant.ORDEROUTFLAG.ORDEROUTFLAGTWO.equals(one.getOutFlag())){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2030);
        }
        if (!Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL.equals(one.getOrderType())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2103);
        }
        if (!Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected.equals(one.getSecondLevelOrderStatus())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2104);
        }
        //同步RTM
        OrderStatusForm rtmtoparm = new OrderStatusForm();
        rtmtoparm.setChannel(1);
        rtmtoparm.setOrderNo(Arrays.asList(selectRtmOrderMasterDataList.getOrderNo()));
        rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
        rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
        this.tailInteractiveService.toRtm(rtmtoparm);

        //修改订单主表
        RtmOrderMasterData rtmOrderMasterData = new RtmOrderMasterData();
        rtmOrderMasterData.setOrderIssueType(Constant.ORDERINSSUETYPE.ORDERINSSUETYPETWO);
        rtmOrderMasterData.setOutFlag(Constant.ORDEROUTFLAG.ORDEROUTFLAGTWO);
        rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
        rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
        rtmOrderMasterData.setOrderDeliveryTime(format);
        rtmOrderMasterDataService.update(rtmOrderMasterData,rtmOrderMasterDataQueryWrapper);
        return ResponseResult.seccess();
    }


    public QueryWrapper<RtmOrderMasterData> rtmOrderMasterDataQueryWrapper(SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) throws JsonProcessingException {
        QueryWrapper<RtmOrderMasterData> qw = new QueryWrapper<>();
        qw.orderByDesc("id");
        qw.eq("order_type",Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
        qw.eq("source",Constant.SOURCE.WAREHOUSE_LINK);
        List<String> orderStatusList = Arrays.asList(Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected,Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
        if (StringUtils.isNotBlank(selectRtmOrderMasterDataList.getGyDoNumber())) {
            qw.eq("gy_do_number",selectRtmOrderMasterDataList.getGyDoNumber());
        }
        if (StringUtils.isNotBlank(selectRtmOrderMasterDataList.getOrderNo())) {
            qw.eq("order_no",selectRtmOrderMasterDataList.getOrderNo());
        }
        if (StringUtils.isNotBlank(selectRtmOrderMasterDataList.getOrderStatus())) {
            if(Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected.equalsIgnoreCase(selectRtmOrderMasterDataList.getOrderStatus())){
                qw.eq("second_level_order_status",selectRtmOrderMasterDataList.getOrderStatus());
            }else if(Constant.RTMORDERSTATUS.RTMORDERTYPESIX.equalsIgnoreCase(selectRtmOrderMasterDataList.getOrderStatus())){
                qw.eq("order_status",selectRtmOrderMasterDataList.getOrderStatus());
            }else{
                qw.eq("order_status",selectRtmOrderMasterDataList.getOrderStatus());
            }
            //qw.eq("order_status",selectRtmOrderMasterDataList.getOrderStatus());
        }else{
            qw.in("second_level_order_status",orderStatusList);
        }
        UserUtilVo userData = UserUtil.getUserData();
        User user = userData.getUser();
        if(!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())){
            qw.in("cdc_code",userData.getUserDataPermission());
        }
        return qw;
    }


    //校验是否为长尾订单方法
    @Override
    public ResponseResult checkDnCode(String dnCode) {
        QueryWrapper<RtmOrderMasterData> rtmOrderMasterDataQueryWrapper = new QueryWrapper();
        rtmOrderMasterDataQueryWrapper.in("gy_do_number", dnCode);
        RtmOrderMasterData one = rtmOrderMasterDataService.getOne(rtmOrderMasterDataQueryWrapper);
        if(Objects.isNull(one)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
        }
        if (!Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL.equals(one.getOrderType())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2103);
        }
        return ResponseResult.seccess();
    }

    /**
     * 广州rdc待取消订单pc端信息
     * @param selectWaitingCancelRtmOrderRequestDTO
     * @return
     */
    @Override
    public ResponseResult selectWaitingCancelRtmOrderMasterDataList(SelectWaitingCancelRtmOrderRequestDTO selectWaitingCancelRtmOrderRequestDTO) {
        log.info("pc端待取消订单查询列表传入的参数为：{}",selectWaitingCancelRtmOrderRequestDTO);
        Integer pageNum = selectWaitingCancelRtmOrderRequestDTO.getPageNum() == null ? 1 : selectWaitingCancelRtmOrderRequestDTO.getPageNum();
        Integer pageSize = selectWaitingCancelRtmOrderRequestDTO.getPageSize() == null ? 20 : selectWaitingCancelRtmOrderRequestDTO.getPageSize();
        Page<RtmOrderMasterData> page = new Page(pageNum, pageSize);
        LambdaQueryWrapper<RtmOrderMasterData> qw = new LambdaQueryWrapper<>();
            qw.orderByDesc(Base::getId);
            qw.eq(RtmOrderMasterData::getSource,Constant.SOURCE.WAREHOUSE_LINK);
            // qw.eq(RtmOrderMasterData::getOrderType,Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
            qw.in(RtmOrderMasterData::getOrderType, Arrays.asList(Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL, Constant.RTMORDERTYPE.RTMORDERTYPETM, Constant.RTMORDERTYPE.RTMORDERTYPEJD_POP));
            //待取消
            qw.eq(RtmOrderMasterData::getOrderStatus,Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
            if (StringUtils.isNotBlank(selectWaitingCancelRtmOrderRequestDTO.getGyDoNumber())) {
                qw.eq(RtmOrderMasterData::getGyDoNumber,selectWaitingCancelRtmOrderRequestDTO.getGyDoNumber());
            }
            if (StringUtils.isNotBlank(selectWaitingCancelRtmOrderRequestDTO.getOrderNo())) {
                qw.eq(RtmOrderMasterData::getOrderNo,selectWaitingCancelRtmOrderRequestDTO.getOrderNo());
            }
            //广州rdc订单信息
            List<String> orderStatusList = Arrays.asList(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled, Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded, Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled);
            if (StringUtils.isNotBlank(selectWaitingCancelRtmOrderRequestDTO.getOrderStatus())) {
                qw.eq(RtmOrderMasterData::getSecondLevelOrderStatus,selectWaitingCancelRtmOrderRequestDTO.getOrderStatus());
            }else{
                qw.in(RtmOrderMasterData::getSecondLevelOrderStatus,orderStatusList);
            }
            if(StringUtils.isNotBlank(selectWaitingCancelRtmOrderRequestDTO.getOrderDeliveryTimeStart())){
                qw.ge(RtmOrderMasterData::getOrderDeliveryTime,selectWaitingCancelRtmOrderRequestDTO.getOrderDeliveryTimeStart());
            }
            if(StringUtils.isNotBlank(selectWaitingCancelRtmOrderRequestDTO.getOrderDeliveryTimeEnd())){
                qw.le(RtmOrderMasterData::getOrderDeliveryTime,selectWaitingCancelRtmOrderRequestDTO.getOrderDeliveryTimeEnd());
            }
        // 用户信息载入
        try {
            UserUtilVo userData = UserUtil.getUserData();
            User user = userData.getUser();
            if(!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())){
                qw.in(RtmOrderMasterData::getCdcCode,userData.getUserDataPermission());
            }
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            ResponseResult.error();
        }
        /*//扫码出库的数据（app）不加载
        qw.and(wrapper ->{
            wrapper.ne(RtmOrderMasterData::getOrderIssueType,Constant.ORDERINSSUETYPE.ORDERINSSUETYPEONE)
                            .or()
                            .ne(RtmOrderMasterData::getOutFlag,Constant.ORDEROUTFLAG.ORDEROUTFLAGTWO);
                }
        );*/
        Page<RtmOrderMasterData> RtmOrderMasterDataPage = this.rtmOrderMasterDataService.page(page, qw);
        List<RtmOrderMasterData> records = RtmOrderMasterDataPage.getRecords();
        for (RtmOrderMasterData record : records) {
            if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped.equals(record.getSecondLevelOrderStatus())) {
                record.setOrderStatus("已发货");
            }

            if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected.equals(record.getSecondLevelOrderStatus())) {
                record.setOrderStatus("已揽收");
            }
        }
        return ResponseResult.seccess(RtmOrderMasterDataPage);
    }

    @Override
    public void downloadLongTailDataStatistics(SelectWaitingCancelRtmOrderRequestDTO selectWaitingCancelRtmOrderRequestDTO) {
        log.info("待取消下载传入的参数为：{}",selectWaitingCancelRtmOrderRequestDTO);
        LambdaQueryWrapper<RtmOrderMasterData> qw = new LambdaQueryWrapper<>();
        qw.orderByDesc(Base::getId);
        qw.eq(RtmOrderMasterData::getSource,Constant.SOURCE.WAREHOUSE_LINK);
        qw.eq(RtmOrderMasterData::getOrderType,Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
        //待取消
        qw.eq(RtmOrderMasterData::getOrderStatus,Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
        if (StringUtils.isNotBlank(selectWaitingCancelRtmOrderRequestDTO.getGyDoNumber())) {
            qw.eq(RtmOrderMasterData::getGyDoNumber,selectWaitingCancelRtmOrderRequestDTO.getGyDoNumber());
        }
        if (StringUtils.isNotBlank(selectWaitingCancelRtmOrderRequestDTO.getOrderNo())) {
            qw.eq(RtmOrderMasterData::getOrderNo,selectWaitingCancelRtmOrderRequestDTO.getOrderNo());
        }
        //广州rdc订单信息
        List<String> orderStatusList = Arrays.asList(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled,Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded);
        if (StringUtils.isNotBlank(selectWaitingCancelRtmOrderRequestDTO.getOrderStatus())) {
            qw.eq(RtmOrderMasterData::getSecondLevelOrderStatus,selectWaitingCancelRtmOrderRequestDTO.getOrderStatus());
        }else{
            qw.in(RtmOrderMasterData::getSecondLevelOrderStatus,orderStatusList);
        }
        if(StringUtils.isNotBlank(selectWaitingCancelRtmOrderRequestDTO.getOrderDeliveryTimeStart())){
            qw.ge(RtmOrderMasterData::getOrderDeliveryTime,selectWaitingCancelRtmOrderRequestDTO.getOrderDeliveryTimeStart());
        }
        if(StringUtils.isNotBlank(selectWaitingCancelRtmOrderRequestDTO.getOrderDeliveryTimeEnd())){
            qw.le(RtmOrderMasterData::getOrderDeliveryTime,selectWaitingCancelRtmOrderRequestDTO.getOrderDeliveryTimeEnd());
        }
        // 用户信息载入
        try {
            UserUtilVo userData = UserUtil.getUserData();
            User user = userData.getUser();
            if(!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())){
                qw.in(RtmOrderMasterData::getCdcCode,userData.getUserDataPermission());
            }
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            ResponseResult.error();
        }
        List<RtmOrderMasterData> dataList = this.rtmOrderMasterDataService.list(qw);
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<RtmOrderMasterDataExport> exportList = new ArrayList<>();
        String fileName = "长尾待取消全量数据统计"+"_"+format+".xlsx";
        try {
            if(!CollectionUtils.isEmpty(dataList)){
                dataList.stream().forEach(x -> {
                    RtmOrderMasterDataExport rtmOrderMasterDataExport = new RtmOrderMasterDataExport();
                    BeanCopier copier = BeanCopier.create(RtmOrderMasterData.class, RtmOrderMasterDataExport.class, false);
                    copier.copy(x, rtmOrderMasterDataExport, null);
                    if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.store_pickup_succeeded.equals(x.getSecondLevelOrderStatus())) {
                        rtmOrderMasterDataExport.setOrderStatus("待取消门店取货成功");
                    }
                    if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled.equals(x.getSecondLevelOrderStatus())) {
                        rtmOrderMasterDataExport.setOrderStatus("已发货-待取消");
                    }
                    exportList.add(rtmOrderMasterDataExport);
                });
            }
            log.info("=================downloadLongTailDataStatistics====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
            AlibabaExcelUtils.MergeExportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), RtmOrderMasterDataExport.class, exportList, fileName);
            log.info("=================downloadLongTailDataStatistics======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
        } catch (IOException e) {
            log.error("downloadLongTailDataStatistics  error:" + e);
        }


    }

    /**
     * 构建出库完成推送记录
     * @param orderNo
     * @param speGyTraceSyncTraceMaster
     * @return
     */
    public TraceOrderOutPushLog convertOutPushLog(String orderNo, String submitShipGoodsDate){
        TraceOrderOutPushLog outPushLog = new TraceOrderOutPushLog();
        outPushLog.setOrderNo(orderNo);
        outPushLog.setSuccessFlag("0");
        //出库完成时间
        outPushLog.setSubmitShipGoodsDate(submitShipGoodsDate);
        outPushLog.setTransType("out");
        outPushLog.setCreated(new Date());
        outPushLog.setUpdated(new Date());
        return  outPushLog;
    }

    /**
     * String 转date
     *
     * @param speGyTraceSyncTraceMaster
     * @return
     */
    public String getDate(SpeGyTraceSyncTraceMaster speGyTraceSyncTraceMaster) {
        String timestamp = speGyTraceSyncTraceMaster.getTimestamp();
        //String转Date
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        SimpleDateFormat simpleDateFormatString = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String newTime = null;
        try {
            Date time = simpleDateFormat.parse(timestamp);
            newTime = simpleDateFormatString.format(time);
            System.out.println("转换以后的时间：：" + newTime);//Sun Feb 02 02:02:02 CST 2020
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return newTime;
    }
}
