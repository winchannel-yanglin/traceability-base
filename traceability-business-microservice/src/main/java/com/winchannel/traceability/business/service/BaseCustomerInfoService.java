package com.winchannel.traceability.business.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.user.dto.CustomerInfoDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-14
 */
public interface BaseCustomerInfoService extends IService<CustomerInfo> {

    ResponseResult getPageList(CustomerInfoDto customerInfoDto);
}
