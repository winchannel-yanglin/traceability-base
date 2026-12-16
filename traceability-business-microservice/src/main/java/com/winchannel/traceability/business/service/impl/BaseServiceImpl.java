package com.winchannel.traceability.business.service.impl;

import com.alibaba.fastjson.JSON;
import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.business.service.BaseService;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.BaseParamsDto;
import com.winchannel.traceability.commons.domain.traceability.model.BaseCustomerGps;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author dingyanqing
 * @site
 * @company
 * @create 2023-02-20 10:21
 */
@Service
@Slf4j
public class BaseServiceImpl implements BaseService {
    @Resource
    private UserInfoService userInfoService;
    @Override
    public ResponseResult checkUserPermissionType(BaseParamsDto baseParamsDto) {
        log.info("BaseServiceImpl-checkUserPermissionType params:{}： " ,baseParamsDto);
        CustomerInfo infoBean = UserUtil.getCurrentUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, baseParamsDto.getUserType(), null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //扫码枪校验仓库是否属于当前登录人(并获取仓库权限)
        if (Constant.LOCATION.LOCATION_YES.equalsIgnoreCase(baseParamsDto.getLocationStatus())) {
            //查询仓库id是否属于当前登录人
            ResponseResult gpsBean = this.getGpsBean(baseParamsDto.getCustomerGpsId(), customerInfo.getId());
            if (!gpsBean.isResult()) {
                return gpsBean;
            }
            //查询仓库名称
            BaseCustomerGps baseCustomerGps = (BaseCustomerGps)gpsBean.getData();
            if(baseCustomerGps != null){
                String permissionType = baseCustomerGps.getPermissionType();
                if(Constant.PERMISSION_TYPE.OUT_PERMISSION.equalsIgnoreCase(baseParamsDto.getPermissionType())){
                // 出库
                    if(Constant.PERMISSION_TYPE.OUT_PERMISSION.equalsIgnoreCase(permissionType) || Constant.PERMISSION_TYPE.OUT_IN_PERMISSION.equalsIgnoreCase(permissionType)){
                        return ResponseResult.seccess(permissionType);
                    }else{
                        return ResponseResult.error(Constant.MESSAGE.CODE_2124);
                    }
                }else if(Constant.PERMISSION_TYPE.IN_PERMISSION.equalsIgnoreCase(baseParamsDto.getPermissionType())){
                // 入库
                    if(Constant.PERMISSION_TYPE.IN_PERMISSION.equalsIgnoreCase(permissionType) || Constant.PERMISSION_TYPE.OUT_IN_PERMISSION.equalsIgnoreCase(permissionType)){
                        return ResponseResult.seccess(permissionType);
                    }else{
                        return ResponseResult.error(Constant.MESSAGE.CODE_2124);
                    }
                }else{
                   return ResponseResult.error("permissionType有误，仅支持，2：出库；3：入库：");
                }
            }else{
                return ResponseResult.error("无定位信息");
            }
        }else{
            return ResponseResult.seccess(2008,"仓库权限不校验，无定位信息");
        }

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
        if (StringUtils.isNotBlank(custName)) {
            if (!customerInfo.getCustName().equals(custName)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2022);
            }
        }
        return new ResponseResult(customerInfo);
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

    @Override
    public ResponseResult getCurrentUser(BaseParamsDto baseParamsDto) {
        log.info("getCurrentUser params :{}",baseParamsDto);
        Integer customerGpsId = baseParamsDto.getCustomerGpsId();
        UserUtilVo currentUserData = UserUtil.getCurrentUserData();
        CustomerInfo currentCustomerInfo = currentUserData.getCustomerInfo();

        User currentUser = currentUserData.getUser();
        //校验仓库信息
        ResponseResult baseCustomerGpsById = userInfoService.getBaseCustomerGpsById(customerGpsId);
        if (!baseCustomerGpsById.getCode().equals(BusinessCode.CODE_OK)) {
            return baseCustomerGpsById;
        }
        if (Objects.isNull(baseCustomerGpsById.getData())) {
            return new ResponseResult<>(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2019);
        }
        BaseCustomerGps gpsBean = JSON.parseObject(JSON.toJSONString(baseCustomerGpsById.getData()), BaseCustomerGps.class);
        if (!gpsBean.getCustId().equals(currentCustomerInfo.getId())) {
            return new ResponseResult<>(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2020);
        }
        // 包含了normal 转库信息，出入库提示信息 测试提交
        return ResponseResult.error();
    }
}
