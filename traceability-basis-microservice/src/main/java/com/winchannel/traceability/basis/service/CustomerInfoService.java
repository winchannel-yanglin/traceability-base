package com.winchannel.traceability.basis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.user.dto.CustomerInfoDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.response.ResponseResult;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/5/1216:58
 */
public interface CustomerInfoService extends IService<CustomerInfo> {
    CustomerInfo getCustomerInfoByCustCode(String custCode);

    ResponseResult getCustomerInfoListPage(CustomerInfoDto customerInfoDto);

    List<CustomerInfo>  getCustomerInfoByParentCode(String custCode);

    CustomerInfo getSpDetailsByrtmPlant(String rtmPlant);

    List<String> selectList(String custType);
}
