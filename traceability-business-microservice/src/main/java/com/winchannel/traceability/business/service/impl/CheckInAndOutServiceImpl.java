package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.winchannel.traceability.business.mapper.SpeGyTraceSyncQrcodeVerMapper;
import com.winchannel.traceability.business.mapper.TraceLableQrcodeMapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.JsonUtil;
import com.winchannel.traceability.business.util.UrlUtils;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CheckInAndOutDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSkuDto;
import com.winchannel.traceability.commons.domain.checkinandout.vo.CheckInAndOutVo;
import com.winchannel.traceability.commons.domain.traceability.dto.GetHashDto;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.MD5Util;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
public class CheckInAndOutServiceImpl implements CheckInAndOutService {
    @Autowired
    TraceMdmProductService iTraceMdmProductService;
    @Autowired
    TraceMdmQrCodeService iTraceMdmQrCodeService;
    @Autowired
    TraceMdmQrCodeHashService iTraceMdmQrCodeHashService;
    @Autowired
    TraceProdMaterialService traceProdMaterialService;
    @Autowired
    TraceMdmQrCodeVerService traceMdmQrCodeVerService;
    @Autowired
    TraceTransService traceTransService;
    @Autowired
    TraceLablePatternService traceLablePatternService;
    @Autowired
    TraceLableQrcodeService traceLableQrcodeService;

    @Autowired
    TraceLableQrcodeMapper traceLableQrcodeMapper;

    @Resource
    private SpeGyTraceSyncQrcodeVerMapper speGyTraceSyncQrcodeVerMapper;
    /**
     * 二维码/条形码校验
     *
     * @param checkInAndOut 二维码/条形码集合
     * @param barCodeType   是否校验条形码标识
     * @param completeFlag  是否校验completeFlag标识
     * @return
     */
    @Override
    public ResponseResult getCheckInAndOut(CheckInAndOutDto checkInAndOut, Integer barCodeType, String completeFlag, String userType) {
        long startTime = System.currentTimeMillis();
        log.info("TraceMdmQrCodeController-getCdcCheckInAndOut-请求: " + !UrlUtils.getCheckUrl(checkInAndOut.getQrCode()));
        if (!UrlUtils.getCheckUrl(checkInAndOut.getQrCode())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        checkInAndOut.setQrCode(UrlUtils.TruncateUrlPage(checkInAndOut.getQrCode()));
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
        //开始校验二维码
        List<String> qrCodeList = Arrays.asList(checkInAndOut.getQrCode().split("!"));
        log.info("TraceMdmQrCodeController-getCdcCheckInAndOut-请求: " + qrCodeList.size());
        if (qrCodeList.size() < 5) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        List<GetHashDto> getHashDtoList = new ArrayList<>();
        checkInAndOutVo.setQrCode(qrCodeList.get(3));
        //版本+唯一二维码 查询当前二维码
        QueryWrapper hashQueryWrapper = new QueryWrapper();
        hashQueryWrapper.eq("qr_code", qrCodeList.get(3));
        hashQueryWrapper.eq("version", qrCodeList.get(0));
        TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
        log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeHashService.getOne end Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (Objects.isNull(traceMdmQrCodeHash)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008);
        }
        //校验hash
        //hash值计算集合
        GetHashDto getHashDto = new GetHashDto();
        getHashDto.setVersion(qrCodeList.get(0));
        getHashDto.setSaleCountry(qrCodeList.get(2));
        getHashDto.setQrCode(qrCodeList.get(3));
        getHashDtoList.add(getHashDto);
        ResponseResult hash1 = this.getHash(getHashDtoList);
        log.info("=================CheckInAndOutServiceImpl-getHash end Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (!hash1.isResult()) {
            return hash1;
        }
        Map<String, String> md5StrMap = (Map<String, String>) hash1.getData();
        String hash = traceMdmQrCodeHash.getHash().toUpperCase(Locale.ROOT);
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-hash: " + hash);
        Date hashCreatedTime = traceMdmQrCodeHash.getCreatedTime();
        String hashCreatedYearMonth = "";
        if(null != hashCreatedTime) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String hashCreatedDate = sdf.format(hashCreatedTime);
            if(StringUtils.isNotBlank(hashCreatedDate)){
                hashCreatedYearMonth = hashCreatedDate.substring(0,7);
            }
        }

        if (!"2026-03".equalsIgnoreCase(hashCreatedYearMonth) && StringUtils.isBlank(md5StrMap.get(hash))) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2010);
        }
        //条形码校验
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-barCodeType: " + barCodeType);
        if (Constant.BARCODETYPE.YES.equals(barCodeType)) {
            //查询条码
            ResponseResult responseResult = this.traceProdMaterialService.selectTraceProdMaterialByBrCode(checkInAndOut.getBarCode());
            log.info("=================CheckInAndOutServiceImpl-traceProdMaterialService.selectTraceProdMaterialByBrCode end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!responseResult.isResult()) {
                return responseResult;
            }
            TraceProdMaterial traceProdMaterial = (TraceProdMaterial) responseResult.getData();
            QueryWrapper productQueryWrapper = new QueryWrapper();
            productQueryWrapper.in("prod_code", traceProdMaterial.getMaterialNo());
            TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmProductService.getOne1 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            checkInAndOutVo.setBarCode(checkInAndOut.getBarCode());
            //校验条形码是否存在
            if (Objects.isNull(traceMdmProduct)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
            }
            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
            checkInAndOutVo.setBarCode(traceProdMaterial.getTireSerialNo());
            checkInAndOutVo.setSkuCode(traceProdMaterial.getMaterialNo());
        }
        //校验已有绑定关系的Completed Flag标识状态
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-completeFlag: " + completeFlag);
        if (Constant.COMPLETEFLAG.COMPLETEFLAGYES.equalsIgnoreCase(completeFlag)) {
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("qr_code", qrCodeList.get(3));
            //校验Completed Flag
            //TraceMdmQrCode traceMdmQrCode = this.iTraceMdmQrCodeService.getOne(qrCodQueryWrapper);
            List<TraceMdmQrCode> traceMdmQrCodeFlagList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeService.list1 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(traceMdmQrCodeFlagList.size()>1){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2099);
            }
            if (traceMdmQrCodeFlagList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
            }
            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeFlagList.get(0);

            if (Constant.COMPLETEFLAG.COMPLETEFLAGX.equalsIgnoreCase(traceMdmQrCode.getCompleteFlag())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2009);
            }
            QueryWrapper productQueryWrapper = new QueryWrapper();
            productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
            TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmProductService.getOne2 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
            checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
        }
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-userType ： "+userType);
        //出库不校验二维码标签
        if(!Constant.TRANSTYPE.OUT.equals(userType)){
            //校验二维码条形码物料号是否相同
//            QueryWrapper traceLableQrcodeQueryWrapper = new QueryWrapper();
//            traceLableQrcodeQueryWrapper.eq("intercept_qr_code", qrCodeList.get(3));
            List<TraceLableQrcode> TraceLableQrcodeList = traceLableQrcodeMapper.getTraceLableQrCodeList("",qrCodeList.get(3));
            log.info("==####校验二维码标签，interceptQrCode:{},TraceLableQrcodeList:{}",qrCodeList.get(3), JsonUtil.toJSONString(TraceLableQrcodeList));
            log.info("=================CheckInAndOutServiceImpl-traceLableQrcodeService.list end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(TraceLableQrcodeList.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-TraceLableQrcodeList: is null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2080);
            }
            TraceLableQrcode traceLableQrcode = TraceLableQrcodeList.get(0);
            QueryWrapper traceLablePatternQrcodeQueryWrapper = new QueryWrapper();
            traceLablePatternQrcodeQueryWrapper.eq("lable_code", traceLableQrcode.getLableCode());
            List<TraceLablePattern> traceLablePatternList = traceLablePatternService.list(traceLablePatternQrcodeQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-traceLablePatternService.list end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(traceLablePatternList.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-traceLablePatternList: is null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2081);
            }
            List<String> skuList = traceLablePatternList.stream().map(TraceLablePattern::getTireSapCode).collect(Collectors.toList());
            if (!skuList.contains(checkInAndOutVo.getSkuCode())) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-checkInAndOutVoSku skuList : "+skuList);
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-checkInAndOutVoSku getSkuCode : "+checkInAndOutVo.getSkuCode());
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2070);
            }
        }
        //以下为后添加qr和br绑定关系校验
        if (Constant.TRANSTYPE.IN.equals(userType) || Constant.TRANSTYPE.BINDING.equals(userType)) {
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("bead_barcode", checkInAndOutVo.getBarCode());
            //查询是否绑定过了
            //TraceMdmQrCode traceMdmQrCode = this.iTraceMdmQrCodeService.getOne(qrCodQueryWrapper);
            List<TraceMdmQrCode> brTraceMdmQrCodeList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeService.list2 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(brTraceMdmQrCodeList.size()>1){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2099);
            }
            if (!brTraceMdmQrCodeList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2119);
            }
            QueryWrapper qrCodQueryWrapper1 = new QueryWrapper();
            qrCodQueryWrapper1.eq("qr_code", qrCodeList.get(3));
            //查询是否绑定过了
            //TraceMdmQrCode traceMdmQrCode1 = this.iTraceMdmQrCodeService.getOne(qrCodQueryWrapper1);
            List<TraceMdmQrCode> qrTraceMdmQrCodeList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper1);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeService.list3 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(qrTraceMdmQrCodeList.size()>1){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2099);
            }
            if (!qrTraceMdmQrCodeList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2015);
            }
        }
        //经销商出库查询
        if (Constant.TRANSTYPE.OUT.equals(userType)) {
            //查询qrCode入库记录
            TraceTrans TraceTrans1 = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode1 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (Objects.isNull(TraceTrans1)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2036);
            }
            //查询qrCode出库记录
            TraceTrans TraceTrans = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode2 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!Objects.isNull(TraceTrans)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041);
            }
            //sp发sp已经发过了提示
//            log.info("CheckInAndOutServiceImpl-getCheckInAndOut-spShip"+checkInAndOut.getSpShip());
//            if(Constant.SOURCE.SP_SHIP.equals(checkInAndOut.getSpShip())){
//                //查询qrCode出库记录
//                TraceTrans spShipTraceTrans = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.SPOUT, Constant.USER_TYPE.SUER_SP);
//                log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode3 end Total " + (System.currentTimeMillis() - startTime) + " ms");
//                if (!Objects.isNull(spShipTraceTrans)) {
//                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041);
//                }
//            }
        }
        //经销商入库查询
        if (Constant.TRANSTYPE.IN.equals(userType)) {
            //查询qrCode入库记录
            TraceTrans TraceTrans1 = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode4 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!Objects.isNull(TraceTrans1)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2078);
            }
        }
        //仓库查询
        if (Constant.TRANSTYPE.BINDING.equals(userType)) {
            //查询qrCode出库记录
            TraceTrans traceTrans1 = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode5 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!Objects.isNull(traceTrans1)) {
                // cdc这里不再返回错误信息而是将之前的出库单信息、经销商出入库信息全部删除
                //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041);
                traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery().eq(TraceTrans::getQrCode,qrCodeList.get(3)));
            }
        }
        return new ResponseResult(checkInAndOutVo);
    }

    /**
     * 二维码/条形码校验
     *
     * @param checkInAndOut 二维码/条形码集合
     * @param barCodeType   是否校验条形码标识
     * @param completeFlag  是否校验completeFlag标识
     * @return
     */
    @Override
    public ResponseResult getCheckInAndOutForCDC(CheckInAndOutDto checkInAndOut, Integer barCodeType, String completeFlag, String userType, String custType) {
        long startTime = System.currentTimeMillis();
        log.info("TraceMdmQrCodeController-getCdcCheckInAndOut-请求: " + !UrlUtils.getCheckUrl(checkInAndOut.getQrCode()));
        if (!UrlUtils.getCheckUrl(checkInAndOut.getQrCode())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        checkInAndOut.setQrCode(UrlUtils.TruncateUrlPage(checkInAndOut.getQrCode()));
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
        //开始校验二维码
        List<String> qrCodeList = Arrays.asList(checkInAndOut.getQrCode().split("!"));
        log.info("TraceMdmQrCodeController-getCdcCheckInAndOut-请求: " + qrCodeList.size());
        if (qrCodeList.size() < 5) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        List<GetHashDto> getHashDtoList = new ArrayList<>();
        checkInAndOutVo.setQrCode(qrCodeList.get(3));
        //版本+唯一二维码 查询当前二维码
        QueryWrapper hashQueryWrapper = new QueryWrapper();
        hashQueryWrapper.eq("qr_code", qrCodeList.get(3));
        hashQueryWrapper.eq("version", qrCodeList.get(0));
        TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
        log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeHashService.getOne end Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (Objects.isNull(traceMdmQrCodeHash)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008);
        }
        //校验hash
        //hash值计算集合
        GetHashDto getHashDto = new GetHashDto();
        getHashDto.setVersion(qrCodeList.get(0));
        getHashDto.setSaleCountry(qrCodeList.get(2));
        getHashDto.setQrCode(qrCodeList.get(3));
        getHashDtoList.add(getHashDto);
        ResponseResult hash1 = this.getHash(getHashDtoList);
        log.info("=================CheckInAndOutServiceImpl-getHash end Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (!hash1.isResult()) {
            return hash1;
        }
        Map<String, String> md5StrMap = (Map<String, String>) hash1.getData();
        String hash = traceMdmQrCodeHash.getHash().toUpperCase(Locale.ROOT);
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-hash: " + hash);
        Date hashCreatedTime = traceMdmQrCodeHash.getCreatedTime();
        String hashCreatedYearMonth = "";
        if(null != hashCreatedTime) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String hashCreatedDate = sdf.format(hashCreatedTime);
            if(StringUtils.isNotBlank(hashCreatedDate)){
                hashCreatedYearMonth = hashCreatedDate.substring(0,7);
            }
        }
        if (!"2026-03".equalsIgnoreCase(hashCreatedYearMonth) && StringUtils.isBlank(md5StrMap.get(hash))) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2010);
        }
        //条形码校验
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-barCodeType: " + barCodeType);
        if (Constant.BARCODETYPE.YES.equals(barCodeType)) {
            //查询条码
            ResponseResult responseResult = this.traceProdMaterialService.selectTraceProdMaterialByBrCode(checkInAndOut.getBarCode());
            log.info("=================CheckInAndOutServiceImpl-traceProdMaterialService.selectTraceProdMaterialByBrCode end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!responseResult.isResult()) {
                return responseResult;
            }
            TraceProdMaterial traceProdMaterial = (TraceProdMaterial) responseResult.getData();
            QueryWrapper productQueryWrapper = new QueryWrapper();
            productQueryWrapper.in("prod_code", traceProdMaterial.getMaterialNo());
            TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmProductService.getOne1 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            checkInAndOutVo.setBarCode(checkInAndOut.getBarCode());
            //校验条形码是否存在
            if (Objects.isNull(traceMdmProduct)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
            }
            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
            checkInAndOutVo.setBarCode(traceProdMaterial.getTireSerialNo());
            checkInAndOutVo.setSkuCode(traceProdMaterial.getMaterialNo());
        }
        //校验已有绑定关系的Completed Flag标识状态
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-completeFlag: " + completeFlag);
        if (Constant.COMPLETEFLAG.COMPLETEFLAGYES.equalsIgnoreCase(completeFlag)) {
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("qr_code", qrCodeList.get(3));
            //校验Completed Flag
            //TraceMdmQrCode traceMdmQrCode = this.iTraceMdmQrCodeService.getOne(qrCodQueryWrapper);
            List<TraceMdmQrCode> traceMdmQrCodeFlagList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeService.list1 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(traceMdmQrCodeFlagList.size()>1){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2099);
            }
            if (traceMdmQrCodeFlagList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
            }
            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeFlagList.get(0);

            if (Constant.COMPLETEFLAG.COMPLETEFLAGX.equalsIgnoreCase(traceMdmQrCode.getCompleteFlag())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2009);
            }
            QueryWrapper productQueryWrapper = new QueryWrapper();
            productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
            TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmProductService.getOne2 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
            checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
        }
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-userType ： "+userType);
        //出库不校验二维码标签
        if(!Constant.TRANSTYPE.OUT.equals(userType)){
            //校验二维码条形码物料号是否相同
//            QueryWrapper traceLableQrcodeQueryWrapper = new QueryWrapper();
//            traceLableQrcodeQueryWrapper.eq("intercept_qr_code", qrCodeList.get(3));
            List<TraceLableQrcode> TraceLableQrcodeList = traceLableQrcodeMapper.getTraceLableQrCodeList("",qrCodeList.get(3));
            log.info("==####校验二维码标签，interceptQrCode:{},TraceLableQrcodeList:{}",qrCodeList.get(3), JsonUtil.toJSONString(TraceLableQrcodeList));
            log.info("=================CheckInAndOutServiceImpl-traceLableQrcodeService.list end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(TraceLableQrcodeList.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-TraceLableQrcodeList: is null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2080);
            }
            TraceLableQrcode traceLableQrcode = TraceLableQrcodeList.get(0);
            QueryWrapper traceLablePatternQrcodeQueryWrapper = new QueryWrapper();
            traceLablePatternQrcodeQueryWrapper.eq("lable_code", traceLableQrcode.getLableCode());
            List<TraceLablePattern> traceLablePatternList = traceLablePatternService.list(traceLablePatternQrcodeQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-traceLablePatternService.list end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(traceLablePatternList.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-traceLablePatternList: is null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2081);
            }
            List<String> skuList = traceLablePatternList.stream().map(TraceLablePattern::getTireSapCode).collect(Collectors.toList());
            if (!skuList.contains(checkInAndOutVo.getSkuCode())) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-checkInAndOutVoSku skuList : "+skuList);
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-checkInAndOutVoSku getSkuCode : "+checkInAndOutVo.getSkuCode());
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2070);
            }
        }
        //以下为后添加qr和br绑定关系校验
        if (Constant.TRANSTYPE.IN.equals(userType) || Constant.TRANSTYPE.BINDING.equals(userType)) {
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("bead_barcode", checkInAndOutVo.getBarCode());
            qrCodQueryWrapper.orderByDesc("id");
            //查询是否绑定过了
            //TraceMdmQrCode traceMdmQrCode = this.iTraceMdmQrCodeService.getOne(qrCodQueryWrapper);
            List<TraceMdmQrCode> brTraceMdmQrCodeList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeService.list2 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(brTraceMdmQrCodeList.size()>1){
                //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2099);
            }
            if (!brTraceMdmQrCodeList.isEmpty()) {
                //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2119);
            }
            QueryWrapper qrCodQueryWrapper1 = new QueryWrapper();
            qrCodQueryWrapper1.eq("qr_code", qrCodeList.get(3));
            //查询是否绑定过了
            //TraceMdmQrCode traceMdmQrCode1 = this.iTraceMdmQrCodeService.getOne(qrCodQueryWrapper1);
            List<TraceMdmQrCode> qrTraceMdmQrCodeList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper1);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeService.list3 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(qrTraceMdmQrCodeList.size()>1){
                //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2099);
            }
            if (!qrTraceMdmQrCodeList.isEmpty()) {
                //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2015);
            }
        }
        //经销商出库查询
        if (Constant.TRANSTYPE.OUT.equals(userType)) {
            //查询qrCode入库记录
            TraceTrans TraceTrans1 = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode1 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (Objects.isNull(TraceTrans1)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2036);
            }
            //查询qrCode出库记录
            TraceTrans TraceTrans = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode2 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!Objects.isNull(TraceTrans)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041);
            }
            //sp发sp已经发过了提示
//            log.info("CheckInAndOutServiceImpl-getCheckInAndOut-spShip"+checkInAndOut.getSpShip());
//            if(Constant.SOURCE.SP_SHIP.equals(checkInAndOut.getSpShip())){
//                //查询qrCode出库记录
//                TraceTrans spShipTraceTrans = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.SPOUT, Constant.USER_TYPE.SUER_SP);
//                log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode3 end Total " + (System.currentTimeMillis() - startTime) + " ms");
//                if (!Objects.isNull(spShipTraceTrans)) {
//                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041);
//                }
//            }
        }
        //经销商入库查询
        if (Constant.TRANSTYPE.IN.equals(userType)) {
            //查询qrCode入库记录
            TraceTrans TraceTrans1 = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode4 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!Objects.isNull(TraceTrans1)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2078);
            }
        }
        //仓库查询
        if (Constant.TRANSTYPE.BINDING.equals(userType)) {
            //查询qrCode出库记录
            //TraceTrans traceTrans1 = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            List<TraceTrans> TraceTransList = this.getTraceTransListByBarcodeAndQrcode(qrCodeList.get(3), checkInAndOut.getBarCode(), Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode5 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!TraceTransList.isEmpty()) {
                // cdc这里不再返回错误信息而是将之前的出库单信息、经销商出入库信息全部删除
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041);
                //traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery().eq(TraceTrans::getQrCode,qrCodeList.get(3)));
            }
        }
        return new ResponseResult(checkInAndOutVo);
    }

    /**
     * 二维码/条形码校验(sp出库新校验 之前校验是防止数据出现错误)
     *
     * @param checkInAndOut 二维码/条形码集合
     * @param barCodeType   是否校验条形码标识
     * @param completeFlag  是否校验completeFlag标识
     * @return
     */
    @Override
    public ResponseResult getCheckInAndOutNew(CheckInAndOutDto checkInAndOut, Integer barCodeType, String completeFlag, String userType) {
        long startTime = System.currentTimeMillis();
        log.info("TraceMdmQrCodeController-getCdcCheckInAndOutNew-请求: " + !UrlUtils.getCheckUrl(checkInAndOut.getQrCode()));
        if (!UrlUtils.getCheckUrl(checkInAndOut.getQrCode())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        checkInAndOut.setQrCode(UrlUtils.TruncateUrlPage(checkInAndOut.getQrCode()));
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
        //开始校验二维码
        List<String> qrCodeList = Arrays.asList(checkInAndOut.getQrCode().split("!"));
        log.info("TraceMdmQrCodeController-getCdcCheckInAndOutNew-请求: " + qrCodeList.size());
        if (qrCodeList.size() < 5) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        checkInAndOutVo.setQrCode(qrCodeList.get(3));
        /*// 采用新的方式出库的时候不再校验qrcode是否在数据qrcode主数据及格式是否存在及正确，直接校验入库记录是否存在即可（条形码同理，但是存在安全漏洞）
        List<GetHashDto> getHashDtoList = new ArrayList<>();
        checkInAndOutVo.setQrCode(qrCodeList.get(3));
        //版本+唯一二维码 查询当前二维码
        QueryWrapper hashQueryWrapper = new QueryWrapper();
        hashQueryWrapper.eq("qr_code", qrCodeList.get(3));
        hashQueryWrapper.eq("version", qrCodeList.get(0));
        TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
        log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeHashService.getOne end Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (Objects.isNull(traceMdmQrCodeHash)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008);
        }
        //校验hash
        //hash值计算集合
        GetHashDto getHashDto = new GetHashDto();
        getHashDto.setVersion(qrCodeList.get(0));
        getHashDto.setSaleCountry(qrCodeList.get(2));
        getHashDto.setQrCode(qrCodeList.get(3));
        getHashDtoList.add(getHashDto);
        ResponseResult hash1 = this.getHash(getHashDtoList);
        log.info("=================CheckInAndOutServiceImpl-getHash end Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (!hash1.isResult()) {
            return hash1;
        }
        Map<String, String> md5StrMap = (Map<String, String>) hash1.getData();
        String hash = traceMdmQrCodeHash.getHash().toUpperCase(Locale.ROOT);
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-hash: " + hash);
        if (StringUtils.isBlank(md5StrMap.get(hash))) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2010);
        }*/
        //条形码校验
        /*log.info("CheckInAndOutServiceImpl-getCheckInAndOut-barCodeType: " + barCodeType);
        if (Constant.BARCODETYPE.YES.equals(barCodeType)) {
            //查询条码
            ResponseResult responseResult = this.traceProdMaterialService.selectTraceProdMaterialByBrCode(checkInAndOut.getBarCode());
            log.info("=================CheckInAndOutServiceImpl-traceProdMaterialService.selectTraceProdMaterialByBrCode end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!responseResult.isResult()) {
                return responseResult;
            }
            TraceProdMaterial traceProdMaterial = (TraceProdMaterial) responseResult.getData();
            QueryWrapper productQueryWrapper = new QueryWrapper();
            productQueryWrapper.in("prod_code", traceProdMaterial.getMaterialNo());
            TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmProductService.getOne1 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            checkInAndOutVo.setBarCode(checkInAndOut.getBarCode());
            //校验条形码是否存在
            if (Objects.isNull(traceMdmProduct)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
            }
            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
            checkInAndOutVo.setBarCode(traceProdMaterial.getTireSerialNo());
            checkInAndOutVo.setSkuCode(traceProdMaterial.getMaterialNo());
        }*/
        //校验已有绑定关系的Completed Flag标识状态
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-completeFlag: " + completeFlag);
        if (Constant.COMPLETEFLAG.COMPLETEFLAGYES.equalsIgnoreCase(completeFlag)) {
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("qr_code", qrCodeList.get(3));
            //校验Completed Flag
            //TraceMdmQrCode traceMdmQrCode = this.iTraceMdmQrCodeService.getOne(qrCodQueryWrapper);
            List<TraceMdmQrCode> traceMdmQrCodeFlagList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeService.list1 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(traceMdmQrCodeFlagList.size()>1){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2099);
            }
            if (traceMdmQrCodeFlagList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
            }
            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeFlagList.get(0);

            if (Constant.COMPLETEFLAG.COMPLETEFLAGX.equalsIgnoreCase(traceMdmQrCode.getCompleteFlag())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2009);
            }
            QueryWrapper productQueryWrapper = new QueryWrapper();
            productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
            TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmProductService.getOne2 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
            checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
        }
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-userType ： "+userType);
        //出库不校验二维码标签
        if(!Constant.TRANSTYPE.OUT.equals(userType)){
            //校验二维码条形码物料号是否相同
//            QueryWrapper traceLableQrcodeQueryWrapper = new QueryWrapper();
//            traceLableQrcodeQueryWrapper.eq("intercept_qr_code", qrCodeList.get(3));
            List<TraceLableQrcode> TraceLableQrcodeList = traceLableQrcodeMapper.getTraceLableQrCodeList("",qrCodeList.get(3));
            log.info("==####校验二维码标签，interceptQrCode:{},TraceLableQrcodeList:{}",qrCodeList.get(3), JsonUtil.toJSONString(TraceLableQrcodeList));
            log.info("=================CheckInAndOutServiceImpl-traceLableQrcodeService.list end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(TraceLableQrcodeList.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-TraceLableQrcodeList: is null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2080);
            }
            TraceLableQrcode traceLableQrcode = TraceLableQrcodeList.get(0);
            QueryWrapper traceLablePatternQrcodeQueryWrapper = new QueryWrapper();
            traceLablePatternQrcodeQueryWrapper.eq("lable_code", traceLableQrcode.getLableCode());
            List<TraceLablePattern> traceLablePatternList = traceLablePatternService.list(traceLablePatternQrcodeQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-traceLablePatternService.list end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(traceLablePatternList.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-traceLablePatternList: is null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2081);
            }
            List<String> skuList = traceLablePatternList.stream().map(TraceLablePattern::getTireSapCode).collect(Collectors.toList());
            if (!skuList.contains(checkInAndOutVo.getSkuCode())) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-checkInAndOutVoSku skuList : "+skuList);
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-checkInAndOutVoSku getSkuCode : "+checkInAndOutVo.getSkuCode());
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2070);
            }
        }
        //以下为后添加qr和br绑定关系校验
        if (Constant.TRANSTYPE.IN.equals(userType) || Constant.TRANSTYPE.BINDING.equals(userType)) {
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("bead_barcode", checkInAndOutVo.getBarCode());
            //查询是否绑定过了
            //TraceMdmQrCode traceMdmQrCode = this.iTraceMdmQrCodeService.getOne(qrCodQueryWrapper);
            List<TraceMdmQrCode> brTraceMdmQrCodeList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeService.list2 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(brTraceMdmQrCodeList.size()>1){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2099);
            }
            if (!brTraceMdmQrCodeList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2016);
            }
            QueryWrapper qrCodQueryWrapper1 = new QueryWrapper();
            qrCodQueryWrapper1.eq("qr_code", qrCodeList.get(3));
            //查询是否绑定过了
            //TraceMdmQrCode traceMdmQrCode1 = this.iTraceMdmQrCodeService.getOne(qrCodQueryWrapper1);
            List<TraceMdmQrCode> qrTraceMdmQrCodeList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper1);
            log.info("=================CheckInAndOutServiceImpl-iTraceMdmQrCodeService.list3 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if(qrTraceMdmQrCodeList.size()>1){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2099);
            }
            if (!qrTraceMdmQrCodeList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2015);
            }
        }
        //经销商出库查询
        if (Constant.TRANSTYPE.OUT.equals(userType)) {
            //查询qrCode入库记录
            TraceTrans TraceTrans1 = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode1 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (Objects.isNull(TraceTrans1)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2036);
            }
            //查询qrCode出库记录
            TraceTrans TraceTrans = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode2 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!Objects.isNull(TraceTrans)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041);
            }
            //查询qrCode出库记录
            TraceTrans traceTransDraft = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.DRAFT, Constant.USER_TYPE.SUER_SP);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode2 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!Objects.isNull(traceTransDraft)
                    && traceTransDraft.getGyDoNumber() != null
                    && checkInAndOut.getDnCode() != null
                    && !traceTransDraft.getGyDoNumber().equals(checkInAndOut.getDnCode())) {
                return new ResponseResult(Constant.RESULT.FALSE,
                        BusinessCode.CODE_NO,
                        Constant.MESSAGE.CODE_2134.replace("{0}", traceTransDraft.getBeadBarcode()).replace("{1}", traceTransDraft.getGyDoNumber()));
            }
            //sp发sp已经发过了提示
//            log.info("CheckInAndOutServiceImpl-getCheckInAndOut-spShip"+checkInAndOut.getSpShip());
//            if(Constant.SOURCE.SP_SHIP.equals(checkInAndOut.getSpShip())){
//                //查询qrCode出库记录
//                TraceTrans spShipTraceTrans = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.SPOUT, Constant.USER_TYPE.SUER_SP);
//                log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode3 end Total " + (System.currentTimeMillis() - startTime) + " ms");
//                if (!Objects.isNull(spShipTraceTrans)) {
//                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041);
//                }
//            }
        }
        //经销商入库查询
        if (Constant.TRANSTYPE.IN.equals(userType)) {
            //查询qrCode入库记录
            TraceTrans TraceTrans1 = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode4 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!Objects.isNull(TraceTrans1)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2078);
            }
        }
        //仓库查询
        if (Constant.TRANSTYPE.BINDING.equals(userType)) {
            //查询qrCode出库记录
            TraceTrans TraceTrans1 = this.getTraceTransListByQrCode(qrCodeList.get(3), Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            log.info("=================CheckInAndOutServiceImpl-getTraceTransListByQrCode5 end Total " + (System.currentTimeMillis() - startTime) + " ms");
            if (!Objects.isNull(TraceTrans1)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041);
            }
        }
        return new ResponseResult(checkInAndOutVo);
    }

    /**
     * 根据条形码返回sku
     *
     * @param getSkuDto
     * @return
     * @throws Exception
     */
    @Override
    public ResponseResult getSku(GetSkuDto getSkuDto) {
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
        QueryWrapper productQueryWrapper = new QueryWrapper();
        ResponseResult responseResult = traceProdMaterialService.selectTraceProdMaterialByBrCode(getSkuDto.getBarCode());
        if (!responseResult.isResult()) {
            return responseResult;
        }
        TraceProdMaterial traceProdMaterial = (TraceProdMaterial) responseResult.getData();
        productQueryWrapper.in("prod_code", traceProdMaterial.getMaterialNo());
        TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
        //校验条形码是否存在
        if (Objects.isNull(traceMdmProduct)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
        }
        checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
        checkInAndOutVo.setBarCode(traceProdMaterial.getTireSerialNo());
        checkInAndOutVo.setSkuCode(traceMdmProduct.getExtCode());
        return new ResponseResult(checkInAndOutVo);
    }


    /**
     * @param map          key是qrCode  value是brCode
     * @param barCodeType  是否校验条形码标识
     * @param completeFlag 是否校验completeFlag标识
     * @return
     */
    @Override
    public ResponseResult getCheckInAndOutByList(Map<String, String> map, Integer barCodeType, String completeFlag,String userType) {
        //返回vo
        List<CheckInAndOutVo> checkInAndOutVoList = new ArrayList<>();
        //错误的qrCode
        List<String> errorList = new ArrayList();
        //截取之后的qrCode
        List<String> qr = new ArrayList();
        //截取之后的版本
        Map<String, String> version = new HashMap();
        //获取所有qrCode
        List<String> qrCodeList = map.entrySet().stream().map(et -> et.getKey().toString()).collect(Collectors.toList());
        //获取所有brCode
        List<String> brCodeList = map.entrySet().stream().map(et -> et.getValue().toString()).collect(Collectors.toList());
        //key是条形码 value为二维码
        Map<String, String> brMap = new HashMap();
        //hash值计算集合
        List<GetHashDto> getHashDtoList = new ArrayList<>();
        //查看二维码是否符合规格，对符合规格的二维码进行拆分
        qrCodeList.forEach(x -> {
            if (!UrlUtils.getCheckUrl(x)) {
                errorList.add(x);
                return;
            }
            String brString = map.get(x);
            String urls = UrlUtils.TruncateUrlPage(x);
            //开始校验二维码
            List<String> qrList = Arrays.asList(urls.split("!"));
            if (qrList.size() < 5) {
                //错误的qr
                errorList.add(qrList.get(3));
            } else {
                GetHashDto getHashDto = new GetHashDto();
                //key是截取之后的二维码  value截取的版本
                version.put(qrList.get(3), qrList.get(0));
                //截取的二维码
                qr.add(qrList.get(3));
                //key是条形码 value为二维码
                brMap.put(brString, qrList.get(3));
                //版本
                getHashDto.setVersion(qrList.get(0));
                //国家
                getHashDto.setSaleCountry(qrList.get(2));
                //二维码
                getHashDto.setQrCode(qrList.get(3));
                //hash值计算集合
                getHashDtoList.add(getHashDto);
            }
        });
        //有错误的二维码
        if (!errorList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012, errorList);
        }
        //二维码 查询数据是否存在
//        QueryWrapper hashQueryWrapper = new QueryWrapper();
//        hashQueryWrapper.in("qr_code", qr);
//        List<TraceMdmQrCodeHash> traceMdmQrCodeHashList = this.iTraceMdmQrCodeHashService.list(hashQueryWrapper);
//        if (traceMdmQrCodeHashList.isEmpty()) {
//            log.info("CheckInAndOutServiceImpl-getCheckInAndOut-traceMdmQrCodeHashList: " + traceMdmQrCodeHashList);
//            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008, qr);
//        }
//        //判断查询的qr和传入的值是否一致不一致提示出不存在的
//        List<String> qrCodeHashList = traceMdmQrCodeHashList.stream().map(m -> m.getQrCode()).collect(Collectors.toList());
//        List<String> qrCodeHashReduce = qr.stream().filter(item -> !qrCodeHashList.contains(item)).collect(Collectors.toList());
//        if (!qrCodeHashReduce.isEmpty()) {
//            log.info("CheckInAndOutServiceImpl-getCheckInAndOut-qrCodeHashReduce: " + qrCodeHashReduce);
//            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2028, qrCodeHashReduce);
//        }
//        //判断查询出的版本号与传入的版本号是否一致
//        List<String> versionErrorList = traceMdmQrCodeHashList.stream().filter(f -> !f.getVersion().equalsIgnoreCase(version.get(f.getQrCode()))).map(t -> t.getQrCode()).collect(Collectors.toList());
//        if (!versionErrorList.isEmpty()) {
//            log.info("CheckInAndOutServiceImpl-getCheckInAndOut-versionErrorList: " + versionErrorList);
//            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008, versionErrorList);
//        }
//        //校验hash
//        ResponseResult hash1 = this.getHash(getHashDtoList);
//        if (!hash1.isResult()) {
//            return hash1;
//        }
//        //key是截取的hash值 value是qrCode
//        Map<String, String> md5StrMap = (Map<String, String>) hash1.getData();
//        //通过TraceMdmQrCodeHash表中的hash值转为List与前台传的hash对比
//        List<String> getHashList = traceMdmQrCodeHashList.stream().map(t -> t.getHash().toUpperCase(Locale.ROOT)).distinct().collect(Collectors.toList());
//        List<String> getHashListReduce = md5StrMap.entrySet().stream().filter(item -> !getHashList.contains(item.getKey())).map(m -> m.getValue()).collect(Collectors.toList());
//        if (!getHashListReduce.isEmpty()) {
//            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2010, getHashListReduce);
//        }
        //条形码校验
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-barCodeType: " + barCodeType);
        if (Constant.BARCODETYPE.YES.equals(barCodeType)) {
            //批量查询brCode是否存在
            ResponseResult responseResult = traceProdMaterialService.selectTraceProdMaterialByBrCodeList(brCodeList);
            if (!responseResult.isResult()) {
                return responseResult;
            }
            //取出数据
            List<TraceProdMaterial> traceProdMaterialList = (List<TraceProdMaterial>) responseResult.getData();
            //取出查询的brCode
            List<String> prodMaterialList = traceProdMaterialList.stream().map(TraceProdMaterial::getTireSerialNo).distinct().collect(Collectors.toList());
            //对比传入和查询的内容是否一致
//            List<String> brError = brCodeList.stream().filter(item -> !prodMaterialList.contains(item)).collect(Collectors.toList());
//            if (!brError.isEmpty()) {
//                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-brError: " + brError);
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011, brError);
//            }
            //返回数据以sku转为List
//            List<String> skuCode = traceProdMaterialList.stream().map(TraceProdMaterial::getMaterialNo).distinct().collect(Collectors.toList());
//            QueryWrapper productQueryWrapper = new QueryWrapper();
//            //查询出sku对应的产品名称
//            productQueryWrapper.in("prod_code", skuCode);
//            List<TraceMdmProduct> list = this.iTraceMdmProductService.list(productQueryWrapper);
//            if (list.isEmpty()) {
//                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-list: " + list);
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
//            }
//            //取出所有查询出的skuCode
//            List<String> skuList = list.stream().map(TraceMdmProduct::getProdCode).distinct().collect(Collectors.toList());
//            //判断查询的skc和传入的值是否一致不一致提示出不存在的
//            List<String> skuReduce = skuCode.stream().filter(item -> !skuList.contains(item)).collect(Collectors.toList());
//            if (!skuReduce.isEmpty()) {
//                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-skuReduce: " + skuReduce);
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011, skuReduce);
//            }
            //把TraceMdmProduct表list集合转为map key是sku  value为产品名称
//            Map<String, String> traceMdmQrCodeMap = list.stream().collect(Collectors.toMap(x -> x.getProdCode(), x -> x.getProdName()));
            //给返回vo赋值
            traceProdMaterialList.forEach(x -> {
                CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
                checkInAndOutVo.setQrCode(brMap.get(x.getTireSerialNo()));
                checkInAndOutVo.setBarCode(x.getTireSerialNo());
                checkInAndOutVo.setSkuCode(x.getMaterialNo());
//                checkInAndOutVo.setProdName(traceMdmQrCodeMap.get(x.getMaterialNo()));
                checkInAndOutVoList.add(checkInAndOutVo);

            });
        }
        //校验有绑定关系的completeFlag标识是否正确
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-completeFlag: " + completeFlag);
        if (Constant.COMPLETEFLAG.COMPLETEFLAGYES.equalsIgnoreCase(completeFlag)) {
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.in("qr_code", qr);
            //校验Completed Flag
            List<TraceMdmQrCode> traceMdmQrCodeList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper);
            if (traceMdmQrCodeList.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-traceMdmQrCodeList: " + traceMdmQrCodeList);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037, qr);
            }
            //取出查询的qrCode
            List<String> qrList = traceMdmQrCodeList.stream().map(TraceMdmQrCode::getQrCode).collect(Collectors.toList());
            //判断查询的qr和传入的值是否一致不一致提示出不存在的
            List<String> qrError = qr.stream().filter(item -> !qrList.contains(item)).collect(Collectors.toList());
            if (!qrError.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-qrError: " + qrError);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037, qrError);
            }
            //查询出的completeFlag标记为x的时候返回错误
            List<String> xErrorList = traceMdmQrCodeList.stream().filter(item -> Constant.COMPLETEFLAG.COMPLETEFLAGX.equalsIgnoreCase(item.getCompleteFlag())).map(m -> m.getQrCode()).collect(Collectors.toList());
            if (!xErrorList.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-xErrorList: " + xErrorList);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "qrCode" + Constant.MESSAGE.CODE_2009, xErrorList);
            }
            //把TraceMdmQrCode表对象根据sku转为list
            List<String> sku = traceMdmQrCodeList.stream().map(TraceMdmQrCode::getSkuCode).collect(Collectors.toList());
            QueryWrapper productQueryWrapper = new QueryWrapper();
            //查询出当前sku对应的产品名称
            productQueryWrapper.in("prod_code", sku);
            List<TraceMdmProduct> list = this.iTraceMdmProductService.list(productQueryWrapper);
            if (list.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-list: " + list);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
            }
            //判断查询的sku和传入的值是否一致不一致提示出不存在的
            List<String> sList1 = list.stream().map(TraceMdmProduct::getProdCode).distinct().collect(Collectors.toList());
            //判断查询的qr和传入的值是否一致不一致提示出不存在的
            List<String> sReduce = sku.stream().filter(item -> !sList1.contains(item)).collect(Collectors.toList());
            if (!sReduce.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-sReduce: " + sReduce);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011, sReduce);
            }
            //把TraceMdmQrCode表list集合转为map key是sku  value为产品名称
            Map<String, String> traceMdmQrCodeMap = list.stream().collect(Collectors.toMap(x -> x.getProdCode(), x -> x.getProdName()));
            traceMdmQrCodeList.forEach(x -> {
                CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
                checkInAndOutVo.setQrCode(x.getQrCode());
                checkInAndOutVo.setBarCode(x.getBeadBarcode());
                checkInAndOutVo.setSkuCode(x.getSkuCode());
                checkInAndOutVo.setProdName(traceMdmQrCodeMap.get(x.getSkuCode()));
                checkInAndOutVoList.add(checkInAndOutVo);
            });
        }
        //出库不校验二维码标签
        if(!Constant.TRANSTYPE.OUT.equals(userType)){
            //校验二维码条形码物料号是否相同
            //开始查询二维码对应的sku
            QueryWrapper traceLableQrcodeQueryWrapper = new QueryWrapper();
            traceLableQrcodeQueryWrapper.in("intercept_qr_code",qr);
            List<TraceLableQrcode> TraceLableQrcodeList = traceLableQrcodeService.list(traceLableQrcodeQueryWrapper);
            if(TraceLableQrcodeList.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-TraceLableQrcodeList: is null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2080);
            }
            //表中查询的qrCode
            List<String> lableCodeQrList = TraceLableQrcodeList.stream().map(TraceLableQrcode::getInterceptQrCode).collect(Collectors.toList());
            //判断查询的qr和传入的值是否一致不一致提示出不存在的
            List<String> lableCodeQrListError = qr.stream().filter(item -> !lableCodeQrList.contains(item)).collect(Collectors.toList());
            if(!lableCodeQrListError.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-lableCodeQrListError: "+lableCodeQrListError);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2070,lableCodeQrListError);
            }
            List<String> lableCodeList = TraceLableQrcodeList.stream().map(TraceLableQrcode::getLableCode).collect(Collectors.toList());
            QueryWrapper traceLablePatternQrcodeQueryWrapper = new QueryWrapper();
            traceLablePatternQrcodeQueryWrapper.in("lable_code", lableCodeList);
            List<TraceLablePattern> traceLablePatternList = traceLablePatternService.list(traceLablePatternQrcodeQueryWrapper);
            if(traceLablePatternList.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-traceLablePatternList: is null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2081);
            }
            //表中查询的LableCode
            List<String> traceLablePatternLableCodeList = traceLablePatternList.stream().map(TraceLablePattern::getLableCode).collect(Collectors.toList());
            //判断查询的LableCode和传入的值是否一致不一致提示出不存在的
            List<String> lableCodeError = lableCodeList.stream().filter(item -> !traceLablePatternLableCodeList.contains(item)).collect(Collectors.toList());
            if(!lableCodeError.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-lableCodeError: "+lableCodeError);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2070,lableCodeError);
            }
            //当前查询的所有br和qrCode
            Map<String, String> bq_map = checkInAndOutVoList.stream().collect(Collectors.toMap(x -> x.getBarCode(), x -> x.getQrCode()));
            //当前查询的所有qr和br
            Map<String, String> qb_map = checkInAndOutVoList.stream().collect(Collectors.toMap(x -> x.getQrCode(), x -> x.getBarCode()));
            //条形码对应的sku
            Map<String, String> m_map = checkInAndOutVoList.stream().collect(Collectors.toMap(m -> m.getBarCode() ,m -> m.getSkuCode()));
            //二维码对应的sku的map
            Map<String, String> h_map = new HashMap<>();
            //组装二维码对应的sku
            TraceLableQrcodeList.forEach(q->{
                traceLablePatternList.forEach(p->{
                    if(q.getLableCode().equals(p.getLableCode())){
                        String br_ = qb_map.get(q.getInterceptQrCode());
                        String sku_ = m_map.get(br_);
                        if(p.getTireSapCode().equals(sku_)){
                            //二维码对应的sku
                            h_map.put(q.getInterceptQrCode(),p.getTireSapCode());
                        }
                    }
                });
            });
            //开始匹配二维码与条形码sku
            List brErrorList = new ArrayList();
            for (String br : bq_map.keySet()) {
                //取出条形码表对应sku
                String skum = m_map.get(br);
                //取出条形码对应的二维码
                String qr_ = bq_map.get(br);
                //取出二维码对应sku
                String skuh = h_map.get(qr_);
                if(!skum.equals(skuh)){
                    brErrorList.add(br);
                }
            }
            if(!brErrorList.isEmpty()){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO,Constant.MESSAGE.CODE_2070,brErrorList);
            }
        }
        return new ResponseResult(checkInAndOutVoList);
    }
    /**
     * sp出库校验
     * @param map          key是qrCode  value是brCode
     * @param barCodeType  是否校验条形码标识
     * @param completeFlag 是否校验completeFlag标识
     * @return
     */
    public ResponseResult getCheckInAndOutByListBySp(Map<String, String> map, Integer barCodeType, String completeFlag,String userType) {
        //返回vo
        List<CheckInAndOutVo> checkInAndOutVoList = new ArrayList<>();
        //错误的qrCode
        List<String> errorList = new ArrayList();
        //截取之后的qrCode
        List<String> qr = new ArrayList();
        //截取之后的版本
        Map<String, String> version = new HashMap();
        //获取所有qrCode
        List<String> qrCodeList = map.entrySet().stream().map(et -> et.getKey().toString()).collect(Collectors.toList());
        //获取所有brCode
        List<String> brCodeList = map.entrySet().stream().map(et -> et.getValue().toString()).collect(Collectors.toList());
        //key是条形码 value为二维码
        Map<String, String> brMap = new HashMap();
        //hash值计算集合
        List<GetHashDto> getHashDtoList = new ArrayList<>();
        //查看二维码是否符合规格，对符合规格的二维码进行拆分
        qrCodeList.forEach(x -> {
            if (!UrlUtils.getCheckUrl(x)) {
                errorList.add(x);
                return;
            }
            String brString = map.get(x);
            String urls = UrlUtils.TruncateUrlPage(x);
            //开始校验二维码
            List<String> qrList = Arrays.asList(urls.split("!"));
            if (qrList.size() < 5) {
                //错误的qr
                errorList.add(qrList.get(3));
            } else {
                GetHashDto getHashDto = new GetHashDto();
                //key是截取之后的二维码  value截取的版本
                version.put(qrList.get(3), qrList.get(0));
                //截取的二维码
                qr.add(qrList.get(3));
                //key是条形码 value为二维码
                brMap.put(brString, qrList.get(3));
                //版本
                getHashDto.setVersion(qrList.get(0));
                //国家
                getHashDto.setSaleCountry(qrList.get(2));
                //二维码
                getHashDto.setQrCode(qrList.get(3));
                //hash值计算集合
                getHashDtoList.add(getHashDto);
            }
        });
        //有错误的二维码
        if (!errorList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012, errorList);
        }
        //条形码校验
        log.info("CheckInAndOutServiceImpl-getCheckInAndOutByListBySp-barCodeType: " + barCodeType);
        if (Constant.BARCODETYPE.YES.equals(barCodeType)) {
            //批量查询brCode是否存在
            ResponseResult responseResult = traceProdMaterialService.selectTraceProdMaterialByBrCodeList(brCodeList);
            if (!responseResult.isResult()) {
                return responseResult;
            }
            //取出数据
            List<TraceProdMaterial> traceProdMaterialList = (List<TraceProdMaterial>) responseResult.getData();
            //取出查询的brCode
            List<String> prodMaterialList = traceProdMaterialList.stream().map(TraceProdMaterial::getTireSerialNo).distinct().collect(Collectors.toList());
            //对比传入和查询的内容是否一致
            List<String> brError = brCodeList.stream().filter(item -> !prodMaterialList.contains(item)).collect(Collectors.toList());
            if (!brError.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOutByListBySp-brError: " + brError);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011, brError);
            }
            //返回数据以sku转为List
//            List<String> skuCode = traceProdMaterialList.stream().map(TraceProdMaterial::getMaterialNo).distinct().collect(Collectors.toList());
//            QueryWrapper productQueryWrapper = new QueryWrapper();
//            //查询出sku对应的产品名称
//            productQueryWrapper.in("prod_code", skuCode);
//            List<TraceMdmProduct> list = this.iTraceMdmProductService.list(productQueryWrapper);
//            if (list.isEmpty()) {
//                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-list: " + list);
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
//            }
//            //取出所有查询出的skuCode
//            List<String> skuList = list.stream().map(TraceMdmProduct::getProdCode).distinct().collect(Collectors.toList());
//            //判断查询的skc和传入的值是否一致不一致提示出不存在的
//            List<String> skuReduce = skuCode.stream().filter(item -> !skuList.contains(item)).collect(Collectors.toList());
//            if (!skuReduce.isEmpty()) {
//                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-skuReduce: " + skuReduce);
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011, skuReduce);
//            }
            //把TraceMdmProduct表list集合转为map key是sku  value为产品名称
//            Map<String, String> traceMdmQrCodeMap = list.stream().collect(Collectors.toMap(x -> x.getProdCode(), x -> x.getProdName()));
            //给返回vo赋值
            traceProdMaterialList.forEach(x -> {
                CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
                checkInAndOutVo.setQrCode(brMap.get(x.getTireSerialNo()));
                checkInAndOutVo.setBarCode(x.getTireSerialNo());
                checkInAndOutVo.setSkuCode(x.getMaterialNo());
//                checkInAndOutVo.setProdName(traceMdmQrCodeMap.get(x.getMaterialNo()));
                checkInAndOutVoList.add(checkInAndOutVo);

            });
        }
        //校验有绑定关系的completeFlag标识是否正确
        log.info("CheckInAndOutServiceImpl-getCheckInAndOutByListBySp-completeFlag: " + completeFlag);
        if (Constant.COMPLETEFLAG.COMPLETEFLAGYES.equalsIgnoreCase(completeFlag)) {
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.in("qr_code", qr);
            //校验Completed Flag
            List<TraceMdmQrCode> traceMdmQrCodeList = this.iTraceMdmQrCodeService.list(qrCodQueryWrapper);
            if (traceMdmQrCodeList.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-traceMdmQrCodeList: " + traceMdmQrCodeList);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037, qr);
            }
            //取出查询的qrCode
            List<String> qrList = traceMdmQrCodeList.stream().map(TraceMdmQrCode::getQrCode).collect(Collectors.toList());
            //判断查询的qr和传入的值是否一致不一致提示出不存在的
            List<String> qrError = qr.stream().filter(item -> !qrList.contains(item)).collect(Collectors.toList());
            if (!qrError.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOutByListBySp-qrError: " + qrError);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037, qrError);
            }
            //查询出的completeFlag标记为x的时候返回错误
            List<String> xErrorList = traceMdmQrCodeList.stream().filter(item -> Constant.COMPLETEFLAG.COMPLETEFLAGX.equalsIgnoreCase(item.getCompleteFlag())).map(m -> m.getQrCode()).collect(Collectors.toList());
            if (!xErrorList.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOutByListBySp-xErrorList: " + xErrorList);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "qrCode" + Constant.MESSAGE.CODE_2009, xErrorList);
            }
            /*//把TraceMdmQrCode表对象根据sku转为list
            List<String> sku = traceMdmQrCodeList.stream().map(TraceMdmQrCode::getSkuCode).collect(Collectors.toList());
            QueryWrapper productQueryWrapper = new QueryWrapper();
            //查询出当前sku对应的产品名称
            productQueryWrapper.in("prod_code", sku);
            List<TraceMdmProduct> list = this.iTraceMdmProductService.list(productQueryWrapper);
            if (list.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-list: " + list);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
            }
            //判断查询的sku和传入的值是否一致不一致提示出不存在的
            List<String> sList1 = list.stream().map(TraceMdmProduct::getProdCode).distinct().collect(Collectors.toList());
            //判断查询的qr和传入的值是否一致不一致提示出不存在的
            List<String> sReduce = sku.stream().filter(item -> !sList1.contains(item)).collect(Collectors.toList());
            if (!sReduce.isEmpty()) {
                log.info("CheckInAndOutServiceImpl-getCheckInAndOut-sReduce: " + sReduce);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011, sReduce);
            }
            //把TraceMdmQrCode表list集合转为map key是sku  value为产品名称
            Map<String, String> traceMdmQrCodeMap = list.stream().collect(Collectors.toMap(x -> x.getProdCode(), x -> x.getProdName()));*/
            traceMdmQrCodeList.forEach(x -> {
                CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
                checkInAndOutVo.setQrCode(x.getQrCode());
                checkInAndOutVo.setBarCode(x.getBeadBarcode());
                checkInAndOutVo.setSkuCode(x.getSkuCode());
                //checkInAndOutVo.setProdName(traceMdmQrCodeMap.get(x.getSkuCode()));
                checkInAndOutVoList.add(checkInAndOutVo);
            });
        }
        //出库不校验二维码标签
        if(!Constant.TRANSTYPE.OUT.equals(userType)){
            //校验二维码条形码物料号是否相同
            //开始查询二维码对应的sku
            QueryWrapper traceLableQrcodeQueryWrapper = new QueryWrapper();
            traceLableQrcodeQueryWrapper.in("intercept_qr_code",qr);
            List<TraceLableQrcode> TraceLableQrcodeList = traceLableQrcodeService.list(traceLableQrcodeQueryWrapper);
            if(TraceLableQrcodeList.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOutByListBySp-TraceLableQrcodeList: is null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2080);
            }
            //表中查询的qrCode
            List<String> lableCodeQrList = TraceLableQrcodeList.stream().map(TraceLableQrcode::getInterceptQrCode).collect(Collectors.toList());
            //判断查询的qr和传入的值是否一致不一致提示出不存在的
            List<String> lableCodeQrListError = qr.stream().filter(item -> !lableCodeQrList.contains(item)).collect(Collectors.toList());
            if(!lableCodeQrListError.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOutByListBySp-lableCodeQrListError: "+lableCodeQrListError);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2070,lableCodeQrListError);
            }
            List<String> lableCodeList = TraceLableQrcodeList.stream().map(TraceLableQrcode::getLableCode).collect(Collectors.toList());
            QueryWrapper traceLablePatternQrcodeQueryWrapper = new QueryWrapper();
            traceLablePatternQrcodeQueryWrapper.in("lable_code", lableCodeList);
            List<TraceLablePattern> traceLablePatternList = traceLablePatternService.list(traceLablePatternQrcodeQueryWrapper);
            if(traceLablePatternList.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOutByListBySp-traceLablePatternList: is null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2081);
            }
            //表中查询的LableCode
            List<String> traceLablePatternLableCodeList = traceLablePatternList.stream().map(TraceLablePattern::getLableCode).collect(Collectors.toList());
            //判断查询的LableCode和传入的值是否一致不一致提示出不存在的
            List<String> lableCodeError = lableCodeList.stream().filter(item -> !traceLablePatternLableCodeList.contains(item)).collect(Collectors.toList());
            if(!lableCodeError.isEmpty()){
                log.info("CheckInAndOutServiceImpl-getCheckInAndOutByListBySp-lableCodeError: "+lableCodeError);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2070,lableCodeError);
            }
            //当前查询的所有br和qrCode
            Map<String, String> bq_map = checkInAndOutVoList.stream().collect(Collectors.toMap(x -> x.getBarCode(), x -> x.getQrCode()));
            //当前查询的所有qr和br
            Map<String, String> qb_map = checkInAndOutVoList.stream().collect(Collectors.toMap(x -> x.getQrCode(), x -> x.getBarCode()));
            //条形码对应的sku
            Map<String, String> m_map = checkInAndOutVoList.stream().collect(Collectors.toMap(m -> m.getBarCode() ,m -> m.getSkuCode()));
            //二维码对应的sku的map
            Map<String, String> h_map = new HashMap<>();
            //组装二维码对应的sku
            TraceLableQrcodeList.forEach(q->{
                traceLablePatternList.forEach(p->{
                    if(q.getLableCode().equals(p.getLableCode())){
                        String br_ = qb_map.get(q.getInterceptQrCode());
                        String sku_ = m_map.get(br_);
                        if(p.getTireSapCode().equals(sku_)){
                            //二维码对应的sku
                            h_map.put(q.getInterceptQrCode(),p.getTireSapCode());
                        }
                    }
                });
            });
            //开始匹配二维码与条形码sku
            List brErrorList = new ArrayList();
            for (String br : bq_map.keySet()) {
                //取出条形码表对应sku
                String skum = m_map.get(br);
                //取出条形码对应的二维码
                String qr_ = bq_map.get(br);
                //取出二维码对应sku
                String skuh = h_map.get(qr_);
                if(!skum.equals(skuh)){
                    brErrorList.add(br);
                }
            }
            if(!brErrorList.isEmpty()){
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO,Constant.MESSAGE.CODE_2070,brErrorList);
            }
        }
        return new ResponseResult(checkInAndOutVoList);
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
    public TraceTrans getTraceTransListByQrCode(String qrCode, String transType, String custType) {
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.eq("qr_code", qrCode);
        traceTransQueryWrapper.eq("trans_type", transType);
        traceTransQueryWrapper.eq("cust_type", custType);
        List<TraceTrans> list = this.traceTransService.list(traceTransQueryWrapper);
        //通过ID倒序取最新的
        List<TraceTrans> collect = list.stream().sorted(Comparator.comparing(TraceTrans::getTransId).reversed()).collect(Collectors.toList());
        if(collect.isEmpty()){
            return  null;
        }
        return collect.get(0);

    }

    public List<TraceTrans> getTraceTransListByBarcodeAndQrcode(String qrcode, String barcode, String transType, String custType) {
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.eq("bead_barcode", barcode);
        traceTransQueryWrapper.eq("qr_code", qrcode);
        traceTransQueryWrapper.eq("trans_type", transType);
        traceTransQueryWrapper.eq("cust_type", custType);
        return this.traceTransService.list(traceTransQueryWrapper);
    }

    /**
     * 通过版本和国家查询出hash值
     *
     * @param getHashDto
     * @return
     */
    public ResponseResult getHash(List<GetHashDto> getHashDto) {
        Map<String, String> md5StrMap = new HashMap();
        QueryWrapper verWrapper = new QueryWrapper();
        List<String> verList = getHashDto.stream().map(GetHashDto::getVersion).distinct().collect(Collectors.toList());
        List<String> countryList = getHashDto.stream().map(GetHashDto::getSaleCountry).distinct().collect(Collectors.toList());
        verWrapper.in("version", verList);
        verWrapper.in("sale_country", countryList);
        List<TraceMdmQrCodeVer> qrCodeVerList = this.traceMdmQrCodeVerService.list(verWrapper);
        if (qrCodeVerList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2043);
        }

        QueryWrapper<SpeGyTraceSyncQrcodeVer> qw = new QueryWrapper<>();
        qw.in("version", verList);
        qw.in("sale_country", countryList);
        List<SpeGyTraceSyncQrcodeVer> qrVerList = speGyTraceSyncQrcodeVerMapper.selectList(qw);
        log.info("==####二维码hash值校验，VERSION：{}，countryList：{}，查询结果qrVerList：{}",JsonUtil.toJSONString(verList),JsonUtil.toJSONString(countryList),JsonUtil.toJSONString(qrVerList));

        //key是版本加国家 value是gyCode
        Map<String, String> traceMdmQrCodeMap = qrCodeVerList.stream().collect(Collectors.toMap(x -> x.getVersion() + x.getSaleCountry(), x -> x.getGycode()));
        getHashDto.forEach(x -> {
            String key = x.getVersion() + x.getSaleCountry();
            log.info("CheckInAndOutServiceImpl-getCheckInAndOut-getHash: key: " + key);
            String gyCode = traceMdmQrCodeMap.get(key);
            log.info("CheckInAndOutServiceImpl-getCheckInAndOut-getHash: gyCode: " + gyCode);
            if (StringUtils.isNotBlank(gyCode)) {
                String md5Str = MD5Util.getMD5Str(x.getQrCode() + gyCode);
                String md5StrSubstring = md5Str.substring(0, 6).toUpperCase(Locale.ROOT);
                //key是截取的hash值 value是qrCode
                md5StrMap.put(md5StrSubstring, x.getQrCode());
            }

            if(CollectionUtils.isNotEmpty(qrVerList)){
                for (SpeGyTraceSyncQrcodeVer speGyTraceSyncQrcodeVer : qrVerList){
                    if(StringUtils.isBlank(speGyTraceSyncQrcodeVer.getGycode())){
                        continue;
                    }
                    String md5Str = MD5Util.getMD5Str(x.getQrCode() + speGyTraceSyncQrcodeVer.getGycode());
                    String md5StrSubstring = md5Str.substring(0, 6).toUpperCase(Locale.ROOT);
                    //key是截取的hash值 value是qrCode
                    md5StrMap.put(md5StrSubstring, x.getQrCode());
                }
            }

        });
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-getHash: " + md5StrMap);
        return new ResponseResult(md5StrMap);
    }

}
