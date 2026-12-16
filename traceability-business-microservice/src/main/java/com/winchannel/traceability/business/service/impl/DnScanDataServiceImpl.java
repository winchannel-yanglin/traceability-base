package com.winchannel.traceability.business.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.business.mapper.DnScanDataMapper;
import com.winchannel.traceability.business.service.IDnScanDataService;
import com.winchannel.traceability.business.service.TraceTransService;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.traceability.dto.BaseParamsDto;
import com.winchannel.traceability.commons.domain.traceability.model.BaseCustomerGps;
import com.winchannel.traceability.commons.domain.traceability.model.DnScanData;
import com.winchannel.traceability.commons.domain.traceability.model.TraceTrans;
import com.winchannel.traceability.commons.domain.traceability.vo.DnScanDataVO;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author dyq
 * @since 2023-02-18
 */
@Service
@Slf4j
public class DnScanDataServiceImpl extends ServiceImpl<DnScanDataMapper, DnScanData> implements IDnScanDataService {

    @Resource
    private UserInfoService userInfoService;
    @Resource
    private TraceTransService traceTransService;


    @Override
    public ResponseResult getUncompletedSapDnCodeList(BaseParamsDto baseParamsDto) {
        log.info("getUncompletedSapDnCodeList service params:{}",baseParamsDto);
        UserUtilVo currentUserData = UserUtil.getCurrentUserData();
        CustomerInfo customerInfoCurrent = currentUserData.getCustomerInfo();
        String userCustCode = customerInfoCurrent.getCustCode();
        //查看仓库当前登录人身份
        baseParamsDto.setUserType(Constant.USER_TYPE.USER_CDC);
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, baseParamsDto.getUserType(), null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //扫码枪校验仓库是否属于当前登录人(并获取仓库名称)
        String factoryName = null;
        if (Constant.LOCATION.LOCATION_YES.equals(baseParamsDto.getLocationStatus())) {
            //查询仓库id是否属于当前登录人
            ResponseResult gpsBean = this.getGpsBean(baseParamsDto.getCustomerGpsId(), customerInfo.getId());
            if (!gpsBean.isResult()) {
                return gpsBean;
            }
            //查询仓库名称
            BaseCustomerGps baseCustomerGps = (BaseCustomerGps)gpsBean.getData();
            if(baseCustomerGps != null){
                factoryName = baseCustomerGps.getFactoryName();
            }
        }
        LambdaQueryWrapper<DnScanData> queryWrapper = Wrappers.<DnScanData>lambdaQuery();
            queryWrapper.eq(DnScanData::getSpCode,userCustCode);
            queryWrapper.eq(DnScanData::getIsDeleted,Constant.IS_DELETED.NOT_DELETED);
        List<DnScanData> scanDataList = this.list(queryWrapper);
        if(!CollectionUtils.isEmpty(scanDataList)){
            List<DnScanDataVO> resultData = new ArrayList<>(scanDataList.size());
            //这里以查询书数据进行分割，但是要忍受还没有入库的数据
            for (DnScanData dnScanData : scanDataList) {
                int count = traceTransService.count(Wrappers.<TraceTrans>lambdaQuery()
                        .eq(TraceTrans::getGyDoNumber, dnScanData.getGyDoNumber())
                        .eq(TraceTrans::getTransType,Constant.TRANSTYPE.OUT)
                        .eq(TraceTrans::getCustType,Constant.USER_TYPE.USER_CDC));
                //已扫数量等于或者大于出库的数量则进行剔除数据(赋值数据)
                if(count>= dnScanData.getNum()){
                    //数据更新，并删除
                    dnScanData.setFactoryName(factoryName);
                    dnScanData.setScanNum(count);
                    dnScanData.setUpdatedTime(new Date());
                    dnScanData.setStatus("1");
                    this.updateById(dnScanData);
                    //删除
                    this.removeById(dnScanData.getId());
                }else{
                    DnScanDataVO dnScanDataVO = BeanUtil.convert(dnScanData, DnScanDataVO.class);
                    //查询出库的数量及缓存的数量
                    int draftCount = traceTransService.count(Wrappers.<TraceTrans>lambdaQuery()
                            .eq(TraceTrans::getGyDoNumber, dnScanData.getGyDoNumber())
                            .eq(TraceTrans::getTransType,Constant.TRANSTYPE.DRAFT)
                            .eq(TraceTrans::getCustType,Constant.USER_TYPE.USER_CDC));
                    int sumCount = count+ draftCount;
                    if(sumCount>= dnScanDataVO.getNum()){
                        dnScanDataVO.setScanNum(dnScanDataVO.getNum());
                    }else{
                        dnScanDataVO.setScanNum(sumCount);
                    }
                    //修改已出库扫描的数量
                    dnScanData.setScanNum(dnScanDataVO.getScanNum());
                    this.updateById(dnScanData);
                    resultData.add(dnScanDataVO);
                }
            }
            return ResponseResult.seccess(BusinessCode.CODE_OK,resultData);
        }else{
            return ResponseResult.seccess(BusinessCode.CODE_1003,null);
        }
    }

    @Override
    @Transactional
    public void saveDnScanData(DnScanData dnScanData) {
        log.info("saveDnScanData service params:{}",dnScanData);
        this.save(dnScanData);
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
        if (StringUtils.isNotBlank(custName)) {
            if (!customerInfo.getCustName().equals(custName)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2022);
            }
        }
        return new ResponseResult(customerInfo);
    }



}
