package com.winchannel.traceability.business.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.business.mapper.TraceTransMapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.DateUtil;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.RetailerDto;
import com.winchannel.traceability.commons.domain.traceability.dto.ScanDataDto;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.domain.traceability.vo.RetailerCheckVo;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.MD5Util;
import lombok.extern.slf4j.Slf4j;
import net.sf.cglib.beans.BeanCopier;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/6/710:36
 */
@Service
@Slf4j
public class RetailerServiceImpl implements RetailerService {

    @Autowired
    TraceMdmQrCodeService traceMdmQrCodeService;

    @Autowired
    TraceMdmQrCodeHashService traceMdmQrCodeHashService;

    @Autowired
    TraceTransService traceTransService;

    @Resource
    UserInfoService userInfoService;

    @Autowired
    TraceTransMapper traceTransMapper;

    @Autowired
    TraceMdmProductService traceMdmProductService;

    @Autowired
    TraceMdmQrCodeVerService traceMdmQrCodeVerService;

    @Autowired
    RtmOrderMasterDataService rtmOrderMasterDataService;


    @Override
    @Transactional
    public ResponseResult retaliterReceiptAndShipp(RetailerDto retailerDto) throws JsonProcessingException {
        List<String> qrCodeList = retailerDto.getQrCode();

        for (String qrCode : qrCodeList) {
            String custCode = retailerDto.getCustCode();
            String transType = retailerDto.getTransType();
            String[] qrCodeArray = qrCode.split("=");
            String qrString = qrCodeArray[1];
            String[] qrDataArray = qrString.split("!");
            ResponseResult userRet = userInfoService.getUserByCustCode(custCode);
            if(userRet.getCode()!=BusinessCode.CODE_OK){
                return userRet;
            }
            User user = JSON.parseObject(JSON.toJSONString(userRet.getData()), User.class);
            if(StringUtil.isEmpty(custCode)||StringUtil.isEmpty(qrCode)||StringUtil.isEmpty(transType)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1007,Constant.MESSAGE.CODE_2005);
            }
            ResponseResult responseResult = this.CheckQrCode(qrDataArray,retailerDto);
            if(responseResult.getCode()!=BusinessCode.CODE_OK){
                return responseResult;
            }
            if(!this.saveTrans(qrDataArray[3], retailerDto, user)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO,Constant.MESSAGE.CODE_2088);
            }
        }

        return new ResponseResult();
    }


    /**
    * @Description: 保存记录到trans表中
    * @throws
    * @author liuhaowen
    * @date 2021/6/7 13:52
    */
    public boolean saveTrans(String qrCode,RetailerDto retailerDto,User user) throws JsonProcessingException {
        // 查询二维码数据
        QueryWrapper<TraceMdmQrCode> productQueryWrapper = new QueryWrapper<TraceMdmQrCode>();
        productQueryWrapper.eq("qr_code",qrCode);
        TraceMdmQrCode data = traceMdmQrCodeService.getOne(productQueryWrapper);
        TraceTrans traceTrans= new TraceTrans();
        traceTrans.setQrCode(qrCode);
        traceTrans.setBeadBarcode(data.getBeadBarcode());
        traceTrans.setTransType(retailerDto.getTransType());
        traceTrans.setOrderNo(retailerDto.getOrderNo());
        traceTrans.setCreatedBy(user.getCode());
        traceTrans.setCustType(Constant.USER_TYPE.SUER_RETAILER);
        traceTrans.setSapCustno(retailerDto.getCustCode());
        traceTrans.setCustName(user.getName());
        traceTrans.setTimeZone(data.getTimeZone());
        traceTrans.setSkuCode(data.getSapMaterialNumber());
        traceTrans.setTimeStamp(DateUtil.getDate());
        traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
        if(StringUtil.isNotEmpty(retailerDto.getWarehouseId())){
            traceTrans.setCustomerGpsId(Integer.parseInt(retailerDto.getWarehouseId()));
        }
        if(Constant.TRANSTYPE.OUT.equals(retailerDto.getTransType())){
            CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
            //rel出库修改完成标识为X
            data.setCompleteFlag(Constant.COMPLETEFLAG.COMPLETEFLAGX);
            if(infoBean.getParentCode().equals(data.getSpCode())){
                data.setIntegralFlag(Constant.INTEGTALFLAG.INTEGTALFLAG_YES);
            }
            traceMdmQrCodeService.updateById(data);
            QueryWrapper<TraceTrans> traceQueryWrapper = new QueryWrapper<TraceTrans>();
            traceQueryWrapper.eq("qr_code",qrCode);
            traceQueryWrapper.eq("sap_custno",retailerDto.getCustCode());
            traceQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_RETAILER);
            traceQueryWrapper.eq("trans_type",Constant.TRANSTYPE.IN);
            TraceTrans traceTransIn = traceTransMapper.selectOne(traceQueryWrapper);
            if(traceTransIn!=null){
                traceTrans.setOrderNo(traceTransIn.getOrderNo());
            }
        }else{
            String orderStatus = Constant.ORDERStATUS.TRUE;
            QueryWrapper<TraceMdmQrCode> qrQueryWrapper1 = new QueryWrapper<TraceMdmQrCode>();
            qrQueryWrapper1.eq("qr_code", qrCode);
            TraceMdmQrCode one = this.traceMdmQrCodeService.getOne(qrQueryWrapper1);
            //把当前的qrCode放入传入订单号中
            if (Constant.ORDERStATUS.ORDERStATUS_SY_FALSE.equals(one.getOrderStatus())){
                orderStatus = Constant.ORDERStATUS.ORDERStATUS_SY_FALSE;
                //退货流程
                QueryWrapper<TraceTrans> traceQueryWrapper = new QueryWrapper<TraceTrans>();
                traceQueryWrapper.eq("qr_code",qrCode);
                traceQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_SP);
                traceQueryWrapper.eq("trans_type",Constant.TRANSTYPE.OUT);
                TraceTrans traceTrans1 = this.traceTransMapper.selectOne(traceQueryWrapper);
                //不存在新增
                if(Objects.isNull(traceTrans1)){
                    List<TraceTrans> traceTrans2 = this.traceTransMapper.selectListByQrCode(qrCode, Constant.USER_TYPE.SUER_SP, Constant.TRANSTYPE.OUT);
                    TraceTrans traceTrans3 = traceTrans2.get(0);
                    TraceTrans traceTransBean = new TraceTrans();
                    BeanCopier copier = BeanCopier.create(TraceTrans.class, TraceTrans.class, false);
                    copier.copy(traceTrans3, traceTransBean, null);
                    traceTransBean.setVersion(traceTrans3.getVersion()+1);
                    traceTransBean.setCreatedTime(new Date());
                    traceTransBean.setCreatedBy(user.getCode());
                    traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                    traceTransService.insertOne(traceTransBean);
                }
                one.setOrderStatus(Constant.ORDERStATUS.TRUE);
                this.traceMdmQrCodeService.updateById(one);
            }
            if(!orderReplacement(qrCode, retailerDto.getOrderNo(),orderStatus)){
                return false;
            }
            List<TraceTrans> traceTransLis = this.traceTransMapper.selectListByQrCode(qrCode, null, null);
            for (TraceTrans trans : traceTransLis) {
                trans.setOrderNo(retailerDto.getOrderNo());
                trans.setUpdatedTime(new Date());
                trans.setVersion(trans.getVersion()+1);
                traceTransService.customUpdateById(trans);
            }
        }
        traceTransService.save(traceTrans);
        return true;
        
    }

    /**
     * 查询二维码与订单号是否匹配
     * @param qrCode 二维码
     * @param orderNo 订单号
     * @param  orderStatus
     */
    public boolean orderReplacement(String qrCode,String orderNo,String orderStatus) throws JsonProcessingException {
        //查询二维码对应sp出库订单号和传入的是否一致
        List<String> qrList = new ArrayList<>();
        QueryWrapper<TraceTrans> traceQueryWrapper1 = new QueryWrapper<TraceTrans>();
        traceQueryWrapper1.eq("qr_code", qrCode);
        traceQueryWrapper1.eq("cust_type", Constant.USER_TYPE.SUER_SP);
        traceQueryWrapper1.eq("trans_type", Constant.TRANSTYPE.OUT);
        //常规流程查询
        TraceTrans traceTrans1  = this.traceTransMapper.selectOne(traceQueryWrapper1);
        //订单号不一致时触发替换
        if (Objects.isNull(traceTrans1) || orderNo.equals(traceTrans1.getOrderNo())) {
            log.info("RetailerServiceImpl-orderReplacement : orderNo atypism" + orderNo);
            log.info("RetailerServiceImpl-orderReplacement : orderNo atypism" + traceTrans1);
            return true;
        }
        //传入的订单号加查询的sku去查询要补数的订单号
        QueryWrapper<TraceTrans> traceQueryWrapper2 = new QueryWrapper<TraceTrans>();
        traceQueryWrapper2.eq("order_no", orderNo);
        traceQueryWrapper2.eq("sku_code", traceTrans1.getSkuCode());
        traceQueryWrapper2.eq("cust_type", Constant.USER_TYPE.SUER_SP);
        traceQueryWrapper2.eq("trans_type", Constant.TRANSTYPE.OUT);
        traceQueryWrapper2.eq("version", 0);
        log.info("order_no : " + orderNo);
        log.info("sku_code : " + traceTrans1.getSkuCode());
        List<TraceTrans> traceTransList = this.traceTransMapper.selectList(traceQueryWrapper2);
        if (traceTransList.isEmpty()) {
            log.info("RetailerServiceImpl-orderReplacement : traceTransList is null");
            return false;
        }
        //根据二维码分组查询出每个sku的状态
        Map<String, List<TraceTrans>> traceTransMap = traceTransList.stream().sorted(Comparator.comparing(TraceTrans::getTransId)).collect(Collectors.groupingBy(TraceTrans::getQrCode));
        log.info("RetailerServiceImpl-orderReplacement  traceTransMap :" + traceTransMap);
        for (String key : traceTransMap.keySet()) {
            List<TraceTrans> traceTrans = traceTransMap.get(key);
            //过滤是否存在门店入库
            traceTrans.stream().forEach(x -> {
                if (!x.getCustType().equals("REL")) {
                    //没有门店入库记录存入集合
                    if (!qrList.contains(key)) {
                        qrList.add(key);
                    }
                }
            });
        }
        if (qrList.isEmpty()) {
            log.info("RetailerServiceImpl-orderReplacement : qrList is null");
            return false;
        }
        //常规流程
        //把传入的订单号 随机取出一个给qrCode对应的订单中
        QueryWrapper<TraceTrans> traceQueryWrapper3 = new QueryWrapper<TraceTrans>();
        traceQueryWrapper3.eq("qr_code", qrList.get(0));
        List<TraceTrans> traceTransList3 = this.traceTransMapper.selectList(traceQueryWrapper3);
        for (TraceTrans trans : traceTransList3) {
            trans.setOrderNo(traceTrans1.getOrderNo());
            traceTransService.updateById(trans);
        }
        if (Constant.ORDERStATUS.ORDERStATUS_SY_FALSE.equals(orderStatus)) {
            traceQueryWrapper3.eq("cust_type", Constant.USER_TYPE.SUER_SP);
            traceQueryWrapper3.eq("trans_type", Constant.TRANSTYPE.OUT);
            TraceTrans traceTrans = this.traceTransMapper.selectOne(traceQueryWrapper3);
            this.traceTransMapper.deleteById(traceTrans);
            QueryWrapper<TraceMdmQrCode> qrQueryWrapper = new QueryWrapper<TraceMdmQrCode>();
            qrQueryWrapper.eq("qr_code", qrList.get(0));
            TraceMdmQrCode  qr = new TraceMdmQrCode();
            qr.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SY_FALSE);
            this.traceMdmQrCodeService.update(qr,qrQueryWrapper);
        }
        return true;
    }
    
    
    /**
    * @Description: 校验二维码真实性
    * @throws
    * @author liuhaowen
    * @date 2021/6/7 11:01
    */
    public ResponseResult CheckQrCode(String[] qrDataArray,RetailerDto retailerDto){

        try {
            String qrCode=qrDataArray[3];
            // 判断长度是否是5位
            if(qrDataArray.length!=5){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1007,Constant.MESSAGE.CODE_2012);
            }
            // 判断二维码是否存在
            QueryWrapper<TraceMdmQrCode> productQueryWrapper = new QueryWrapper<TraceMdmQrCode>();
            productQueryWrapper.eq("qr_code",qrCode);
            //TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeService.getOne(productQueryWrapper);
            List<TraceMdmQrCode> qrTraceMdmQrCodeList = this.traceMdmQrCodeService.list(productQueryWrapper);
            if(qrTraceMdmQrCodeList.size()>1){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2099);
            }
            if(qrTraceMdmQrCodeList.isEmpty()){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO,Constant.MESSAGE.CODE_2037);
            }
            TraceMdmQrCode traceMdmQrCode = qrTraceMdmQrCodeList.get(0);
            //版本+唯一二维码 查询当前hash数据是否存在
            QueryWrapper<TraceMdmQrCodeHash> hashQueryWrapper = new QueryWrapper();
            hashQueryWrapper.eq("qr_code", qrCode);
            hashQueryWrapper.eq("version",qrDataArray[0]);
            TraceMdmQrCodeHash traceMdmQrCodeHash = this.traceMdmQrCodeHashService.getOne(hashQueryWrapper);
            if (Objects.isNull(traceMdmQrCodeHash)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008);
            }
//            if ( "X".equalsIgnoreCase(traceMdmQrCode.getCompleteFlag())) {
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO,  Constant.MESSAGE.CODE_2009);
//            }
            //校验hash
            String md5Str =this.checkHash(qrCode,qrDataArray[0],qrDataArray[2]);
            String hash = traceMdmQrCodeHash.getHash();
            Date hashCreatedTime = traceMdmQrCodeHash.getCreatedTime();
            String hashCreatedYearMonth = "";
            if(null != hashCreatedTime) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String hashCreatedDate = sdf.format(hashCreatedTime);
                if(StringUtils.isNotBlank(hashCreatedDate)){
                    hashCreatedYearMonth = hashCreatedDate.substring(0,7);
                }
            }
            if (!"2026-03".equalsIgnoreCase(hashCreatedYearMonth) && !hash.equals(md5Str)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO,  Constant.MESSAGE.CODE_2010);
            }
            QueryWrapper<TraceTrans> traceQueryWrapper = new QueryWrapper();
            traceQueryWrapper.eq("qr_code",qrCode);
            if(Constant.TRANSTYPE.IN.equals(retailerDto.getTransType())){
                traceQueryWrapper.eq("order_no",retailerDto.getOrderNo());
            }
            if(Constant.TRANSTYPE.OUT.equals(retailerDto.getTransType())){
                traceQueryWrapper.eq("sap_custno",retailerDto.getCustCode());
            }
            traceQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_RETAILER);
            traceQueryWrapper.eq("trans_type",retailerDto.getTransType());
            TraceTrans traceTrans = traceTransMapper.selectOne(traceQueryWrapper);
            if(traceTrans!=null){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO,  Constant.MESSAGE.CODE_2032);
            }
            if(Constant.TRANSTYPE.IN.equals(retailerDto.getTransType())){
                //订单状态为非取消的时候校验服务商是否出库
                if (Constant.ORDERStATUS.TRUE.equals(traceMdmQrCode.getOrderStatus())){
                    if(!this.checkSpOutBount(qrCode)){
                        return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO,  Constant.MESSAGE.CODE_2057);
                    }
                }
                QueryWrapper<TraceTrans> tracequery = new QueryWrapper();
                tracequery.eq("qr_code",qrCode);
                tracequery.eq("trans_type",Constant.TRANSTYPE.IN);
                tracequery.eq("cust_type",Constant.USER_TYPE.SUER_RETAILER);
                TraceTrans traceTranIn = traceTransMapper.selectOne(tracequery);
                if(traceTranIn!=null){
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO,  Constant.MESSAGE.CODE_2032);
                }
            }
//            if(Constant.TRANSTYPE.OUT.equals(retailerDto.getTransType())){
//                QueryWrapper<TraceTrans> tracequery = new QueryWrapper();
//                tracequery.eq("qr_code",qrCode);
//                tracequery.eq("trans_type",Constant.TRANSTYPE.IN);
//                tracequery.eq("sap_custno",retailerDto.getCustCode());
//                TraceTrans traceTranIn = traceTransMapper.selectOne(tracequery);
//                if(traceTranIn==null){
//                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO,  Constant.MESSAGE.CODE_2033);
//                }
//            }

            // 根据sku获取名字
            QueryWrapper<TraceMdmProduct> prodQueryWrapper = new QueryWrapper();
            prodQueryWrapper.eq("prod_code",traceMdmQrCode.getSkuCode());
            TraceMdmProduct prodOne = traceMdmProductService.getOne(prodQueryWrapper);


            RetailerCheckVo retailerCheckVo= new RetailerCheckVo();
            retailerCheckVo.setQrCode(traceMdmQrCode.getQrCode());
            retailerCheckVo.setSkuCode(traceMdmQrCode.getSkuCode());
            retailerCheckVo.setSkuName(prodOne.getProdName());
            return new ResponseResult(retailerCheckVo);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1007,Constant.MESSAGE.CODE_2012);
        }
    }

    /**
    * @Description: 校验二维码是否SP出库
    * @throws
    * @author liuhaowen
    * @date 2021/8/10 14:00
    */
    public boolean checkSpOutBount(String qrCode){
        QueryWrapper<TraceTrans> traceQueryWrapper = new QueryWrapper();
        traceQueryWrapper.eq("qr_code",qrCode);
        traceQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_SP);
        traceQueryWrapper.eq("trans_type",Constant.TRANSTYPE.OUT);
        List<TraceTrans> traceTrans = traceTransMapper.selectList(traceQueryWrapper);
        return traceTrans.size()>0;
    }

    /**
    * @Description: hash算法
    * @throws
    * @author liuhaowen
    * @date 2021/8/10 13:57
    */
    public String checkHash(String qrCode,String version,String saleCountry){
        QueryWrapper<TraceMdmQrCodeVer> verWrapper = new QueryWrapper();
        verWrapper.eq("version", version);
        verWrapper.eq("sale_country", saleCountry);
        List<TraceMdmQrCodeVer> list = traceMdmQrCodeVerService.list(verWrapper);
        TraceMdmQrCodeVer traceMdmQrCodeVer=list.get(0);
        String md5Str = MD5Util.getMD5Str(qrCode + traceMdmQrCodeVer.getGycode());
        String md5StrSubstring = md5Str.substring(0, 6).toUpperCase(Locale.ROOT);
        return md5StrSubstring;
    }

    @Override
    public ResponseResult queryOrderScanData(ScanDataDto scanDataDto) {

        List<TraceTrans> traceTrans = traceTransMapper.queryOrderScanDataByType(scanDataDto.getOrderNo(),scanDataDto.getTransType());
        return new ResponseResult(traceTrans);
    }

    @Override
    public ResponseResult checkQrCodeAndRetSkuData(RetailerDto retailerDto) {
        log.info("checkQrCodeAndRetSkuData 检查二维码传入的参数为：{}",retailerDto);
        try {
            String[] qrCodeArray = retailerDto.getQrCode().get(0).split("=");
            String qrString = qrCodeArray[1];
            String[] qrDataArray = qrString.split("!");
            ResponseResult responseResult = this.CheckQrCode(qrDataArray,retailerDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1007,Constant.MESSAGE.CODE_2012);
        }
    }

    @Override
    public ResponseResult retaliterReceipt(RetailerDto retailerDto){
        String custCode = retailerDto.getCustCode();
        String orderNo = retailerDto.getOrderNo();
        if(StringUtil.isEmpty(custCode)||StringUtil.isEmpty(orderNo)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1007,Constant.MESSAGE.CODE_2005);
        }
        User user = null;
        boolean isLongtail = false;
        if("L".equalsIgnoreCase(orderNo.substring(0,1)) || "A".equalsIgnoreCase(orderNo.substring(0,1))){
            isLongtail = true;
            ResponseResult userRet = userInfoService.getUserByCustCode(custCode);
            if(userRet.getCode()!=BusinessCode.CODE_OK){
                return userRet;
            }
            user = JSON.parseObject(JSON.toJSONString(userRet.getData()), User.class);
        }
//        QueryWrapper<TraceMdmQrCode> productQueryWrapper = new QueryWrapper<TraceMdmQrCode>();
//        productQueryWrapper.eq("order_code",orderNo);
//        List<TraceMdmQrCode> list = traceMdmQrCodeService.list(productQueryWrapper);
        List<RtmOrderMasterData> rtmOrderMasterData = rtmOrderMasterDataService.getBaseMapper().selectList(new LambdaQueryWrapper<RtmOrderMasterData>()
                .eq(RtmOrderMasterData::getOrderNo, orderNo)
                .eq(RtmOrderMasterData::getIsDeleted, 0));

        // 长尾的确认收货
        if(rtmOrderMasterData.size()>0){
            QueryWrapper<TraceMdmQrCode> productQueryWrapper = new QueryWrapper<TraceMdmQrCode>();
            productQueryWrapper.eq("rtm_order",orderNo);
            List<TraceMdmQrCode> list = traceMdmQrCodeService.list(productQueryWrapper);
            if(list.size()>0){
                for (TraceMdmQrCode trans : list) {
                    QueryWrapper<TraceTrans> traceTransQueryWrapper= new QueryWrapper<>();
                    traceTransQueryWrapper.eq("qr_code",trans.getQrCode());
                    traceTransQueryWrapper.eq("trans_type",Constant.TRANSTYPE.IN);;
                    traceTransQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_RETAILER);
                    List<TraceTrans> listTrace = traceTransService.list(traceTransQueryWrapper);
                    if(listTrace.size()==0){
                        TraceTrans traceTrans= new TraceTrans();
                        traceTrans.setQrCode(trans.getQrCode());
                        traceTrans.setBeadBarcode(trans.getBeadBarcode());
                        traceTrans.setTransType(Constant.TRANSTYPE.IN);
                        traceTrans.setOrderNo(retailerDto.getOrderNo());

                        traceTrans.setCreatedBy(user.getCode());
                        traceTrans.setCustType(Constant.USER_TYPE.SUER_RETAILER);
                        if(isLongtail){
                            traceTrans.setSapCustno(retailerDto.getCustCode());
                            traceTrans.setCustName(user.getName());
                        }else{
                            traceTrans.setSapCustno(trans.getSpCode());
                            traceTrans.setCustName(trans.getSpName());
                        }
                        traceTrans.setTimeZone(trans.getTimeZone());
                        traceTrans.setSkuCode(trans.getSkuCode());
                        traceTrans.setTimeStamp(DateUtil.getDate());
                        traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
                        traceTrans.setCustomerGpsId(user.getCustId());
                        traceTrans.setGyDoNumber(trans.getGyDoNumber());
                        traceTransService.save(traceTrans);
                    }
                }
            }
        }else{
            ResponseResult userRet = userInfoService.getUserByCustCode(custCode);
            if(userRet.getCode()!=BusinessCode.CODE_OK){
                return userRet;
            }
            user = JSON.parseObject(JSON.toJSONString(userRet.getData()), User.class);
            // 非长尾
            QueryWrapper<TraceTrans> qw = new QueryWrapper<>();
            qw.eq("order_no",orderNo);
            qw.eq("trans_type",Constant.TRANSTYPE.OUT);
            qw.eq("cust_type",Constant.USER_TYPE.SUER_SP);
            List<TraceTrans> list = traceTransMapper.selectList(qw);
            if(list.size()>0){
                for (TraceTrans trans : list) {
                    QueryWrapper<TraceTrans> traceTransQueryWrapper= new QueryWrapper<>();
                    traceTransQueryWrapper.eq("qr_code",trans.getQrCode());
                    traceTransQueryWrapper.eq("trans_type",Constant.TRANSTYPE.IN);;
                    traceTransQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_RETAILER);
                    List<TraceTrans> listTrace = traceTransService.list(traceTransQueryWrapper);
                    if(listTrace.size()==0){
                        TraceTrans traceTrans= new TraceTrans();
                        traceTrans.setQrCode(trans.getQrCode());
                        traceTrans.setBeadBarcode(trans.getBeadBarcode());
                        traceTrans.setTransType(Constant.TRANSTYPE.IN);
                        traceTrans.setOrderNo(retailerDto.getOrderNo());
                        traceTrans.setCreatedBy(user.getCode());
                        traceTrans.setCustType(Constant.USER_TYPE.SUER_RETAILER);
                        traceTrans.setSapCustno(retailerDto.getCustCode());
                        traceTrans.setCustName(user.getName());
                        traceTrans.setTimeZone(trans.getTimeZone());
                        traceTrans.setSkuCode(trans.getSkuCode());
                        traceTrans.setTimeStamp(DateUtil.getDate());
                        traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
                        traceTrans.setCustomerGpsId(user.getCustId());
                        traceTrans.setGyDoNumber(trans.getGyDoNumber());
                        traceTransService.save(traceTrans);
                    }
                }
            }
        }

        return ResponseResult.seccess();
    }

    @Override
    public ResponseResult deliveryReceipt(RetailerDto retailerDto)  throws JsonProcessingException{
        log.info("RetailerServiceImpl------deliveryReceipt +retailerDto"+retailerDto);
        if (retailerDto.getQrCode().isEmpty() || retailerDto.getQrCode().size()==0) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1007,Constant.MESSAGE.CODE_2005);
        }
        for( String qrCodes :retailerDto.getQrCode()){
            if(StringUtil.isEmpty(qrCodes)){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1007,Constant.MESSAGE.CODE_2005);
            }
            String[] qrCodeArray = qrCodes.split("=");
            String qrString = qrCodeArray[1];
            String[] qrDataArray = qrString.split("!");
            if(qrDataArray.length!=5){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1007,Constant.MESSAGE.CODE_2012);
            }
            String qrCode = qrDataArray[3];
            UserUtilVo userData = UserUtil.getUserData();
            String parentCode = userData.getCustomerInfo().getParentCode();
            log.info("门店售出CustomerInfo：{}",JSON.toJSONString(userData.getCustomerInfo()));
            boolean  flag = this.checkRelInBount(qrCode,parentCode);
            QueryWrapper<TraceMdmQrCode> productQueryWrapper = new QueryWrapper<TraceMdmQrCode>();
            productQueryWrapper.eq("qr_code",qrCode);
            List<TraceMdmQrCode> list = traceMdmQrCodeService.list(productQueryWrapper);
            if(list.size()>0){
                for (TraceMdmQrCode traceMdmQrCode : list) {
                    this.saveTraceTransIn(traceMdmQrCode, retailerDto,userData.getUser());
                    TraceTrans traceTrans= new TraceTrans();
                    traceTrans.setQrCode(traceMdmQrCode.getQrCode());
                    traceTrans.setBeadBarcode(traceMdmQrCode.getBeadBarcode());
                    traceTrans.setTransType(Constant.TRANSTYPE.OUT);
                    traceTrans.setOrderNo(retailerDto.getOrderNo());
                    traceTrans.setCreatedBy(userData.getUser().getCode());
                    traceTrans.setCustType(Constant.USER_TYPE.SUER_RETAILER);
                    traceTrans.setSapCustno(retailerDto.getCustCode());
                    traceTrans.setCustName(userData.getUser().getName());
                    traceTrans.setTimeZone(traceMdmQrCode.getTimeZone());
                    traceTrans.setSkuCode(traceMdmQrCode.getSapMaterialNumber());
                    traceTrans.setTimeStamp(DateUtil.getDate());
                    traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
                    if(StringUtil.isNotEmpty(retailerDto.getWarehouseId())){
                        traceTrans.setCustomerGpsId(Integer.parseInt(retailerDto.getWarehouseId()));
                    }
                    if (flag){
                        traceMdmQrCode.setRelCollusionFlag("0");
                    } else{
                        traceMdmQrCode.setRelCollusionFlag("1");
                    }
                    traceMdmQrCode.setUpdatedBy(userData.getUser().getCode());
                    //rel出库修改完成标识为X
                    traceMdmQrCode.setCompleteFlag(Constant.COMPLETEFLAG.COMPLETEFLAGX);
                    if(parentCode.equals(traceMdmQrCode.getSpCode())){
                        traceMdmQrCode.setIntegralFlag(Constant.INTEGTALFLAG.INTEGTALFLAG_YES);
                    }
                    traceMdmQrCodeService.saveOrUpdate(traceMdmQrCode);
                    // 保存之前先删除之前出库记录
                    this.deleteTraceTrans(traceTrans);
                    traceTransService.save(traceTrans);
                }
            }

        }

        return ResponseResult.seccess();
    }

    /**
    * @Description: ${todo}
    * @throws
    * @author liuhaowen
    * @date 2022/1/25 15:32
    */
    public void deleteTraceTrans(TraceTrans traceTrans){
        QueryWrapper<TraceTrans> traceTransQueryWrapper= new QueryWrapper<>();
        traceTransQueryWrapper.eq("qr_code",traceTrans.getQrCode());
        traceTransQueryWrapper.eq("trans_type",Constant.TRANSTYPE.IN);
        traceTransQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_RETAILER);
        traceTransQueryWrapper.eq("is_deleted",Constant.IS_DELETED.NOT_DELETED);
        List<TraceTrans> listIn = traceTransService.list(traceTransQueryWrapper);
        if(listIn.size()>0){
            for (TraceTrans trans : listIn) {
                trans.setIsDeleted(Constant.IS_DELETED.DELETED);
                traceTransService.saveOrUpdate(trans);
            }
        }
    }
    /**
    * @Description: 查询qrcode门店是否入库，否：增加入库记录
    * @throws
    * @author liuhaowen
    * @date 2022/1/24 13:53
    */
    public void saveTraceTransIn(TraceMdmQrCode traceMdmQrCode,RetailerDto retailerDto,User user){
        QueryWrapper<TraceTrans> traceTran= new QueryWrapper<>();
        traceTran.eq("qr_code",traceMdmQrCode.getQrCode());
        traceTran.eq("trans_type",Constant.TRANSTYPE.OUT);
        traceTran.eq("cust_type",Constant.USER_TYPE.SUER_SP);
        List<TraceTrans> listOrder = traceTransService.list(traceTran);
        log.info("RetailerServiceImpl------saveTraceTransIn +listOrder"+listOrder);
        if(listOrder.size()>0){
            TraceTrans traceTransOutData = listOrder.get(0);
            retailerDto.setOrderNo(traceTransOutData.getOrderNo());
            QueryWrapper<TraceTrans> traceTranRel= new QueryWrapper<>();
            traceTranRel.eq("order_no",traceTransOutData.getOrderNo());
            traceTranRel.eq("trans_type",Constant.TRANSTYPE.OUT);
            traceTranRel.eq("cust_type",Constant.USER_TYPE.SUER_SP);
            List<TraceTrans> list= traceTransService.list(traceTranRel);
            if(list.size()>0){
                for (TraceTrans traceTransIn : list) {
                    QueryWrapper<TraceTrans> traceTransQueryWrapper= new QueryWrapper<>();
                    traceTransQueryWrapper.eq("qr_code",traceTransIn.getQrCode());
                    traceTransQueryWrapper.eq("trans_type",Constant.TRANSTYPE.IN);
                    traceTransQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_RETAILER);
                    List<TraceTrans> listIn = traceTransService.list(traceTransQueryWrapper);
                    log.info("RetailerServiceImpl------saveTraceTransIn +listIn"+listIn);
                    if(listIn.size()==0){
                        this.saveTrace(traceTransIn,retailerDto,user);
                    }
                }
            }
            traceMdmQrCode.setOrderCode(traceTransOutData.getOrderNo());
            traceMdmQrCodeService.saveOrUpdate(traceMdmQrCode);
        }
//        else{
//            this.saveTraceForQr(traceMdmQrCode,retailerDto,user);
//        }

    }

    public void saveTrace(TraceTrans traceTransIn,RetailerDto retailerDto,User user){
        QueryWrapper<TraceTrans> traceTransQueryWrapper= new QueryWrapper<>();
        traceTransQueryWrapper.eq("qr_code",traceTransIn.getQrCode());
        traceTransQueryWrapper.eq("trans_type",Constant.TRANSTYPE.IN);
        traceTransQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_RETAILER);
        List<TraceTrans> listIn = traceTransService.list(traceTransQueryWrapper);
        log.info("RetailerServiceImpl------saveTraceTransIn +listIn"+listIn);
        if(listIn.size()==0){
            TraceTrans traceTrans= new TraceTrans();
            traceTrans.setQrCode(traceTransIn.getQrCode());
            traceTrans.setBeadBarcode(traceTransIn.getBeadBarcode());
            traceTrans.setTransType(Constant.TRANSTYPE.IN);
            traceTrans.setOrderNo(retailerDto.getOrderNo());
            traceTrans.setCreatedBy(user.getCode());
            traceTrans.setCustType(Constant.USER_TYPE.SUER_RETAILER);
            traceTrans.setSapCustno(retailerDto.getCustCode());
            traceTrans.setCustName(user.getName());
            traceTrans.setTimeZone(traceTransIn.getTimeZone());
            traceTrans.setSkuCode(traceTransIn.getSkuCode());
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCustomerGpsId(user.getCustId());
            traceTransService.save(traceTrans);
        }

    }
    /**
    * @Description: 根据qr保存
    * @throws
    * @author liuhaowen
    * @date 2022/1/25 14:32
    */
    public void saveTraceForQr(TraceMdmQrCode traceMdmQrCode,RetailerDto retailerDto,User user){
        QueryWrapper<TraceTrans> traceTransQueryWrapper= new QueryWrapper<>();
        traceTransQueryWrapper.eq("qr_code",traceMdmQrCode.getQrCode());
        traceTransQueryWrapper.eq("trans_type",Constant.TRANSTYPE.IN);
        traceTransQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_RETAILER);
        List<TraceTrans> listIn = traceTransService.list(traceTransQueryWrapper);
        log.info("RetailerServiceImpl------saveTraceTransIn +listIn"+listIn);
        if(listIn.size()==0){
            TraceTrans traceTrans= new TraceTrans();
            traceTrans.setQrCode(traceMdmQrCode.getQrCode());
            traceTrans.setBeadBarcode(traceMdmQrCode.getBeadBarcode());
            traceTrans.setTransType(Constant.TRANSTYPE.IN);
            traceTrans.setOrderNo(retailerDto.getOrderNo());
            traceTrans.setCreatedBy(user.getCode());
            traceTrans.setCustType(Constant.USER_TYPE.SUER_RETAILER);
            traceTrans.setSapCustno(retailerDto.getCustCode());
            traceTrans.setCustName(user.getName());
            traceTrans.setTimeZone(traceMdmQrCode.getTimeZone());
            traceTrans.setSkuCode(traceMdmQrCode.getSkuCode());
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCustomerGpsId(user.getCustId());
            traceTransService.save(traceTrans);
        }

    }

    private boolean checkRelInBount(String qrCode,String custCode){
        QueryWrapper<TraceTrans> traceQueryWrapper = new QueryWrapper();
        traceQueryWrapper.eq("qr_code",qrCode);
        traceQueryWrapper.eq("cust_type",Constant.USER_TYPE.SUER_SP);
        traceQueryWrapper.eq("trans_type",Constant.TRANSTYPE.OUT);
        traceQueryWrapper.eq("sap_custno",custCode);
        List<TraceTrans> traceTrans = traceTransMapper.selectList(traceQueryWrapper);
        return traceTrans.size()>0;
    }
}
