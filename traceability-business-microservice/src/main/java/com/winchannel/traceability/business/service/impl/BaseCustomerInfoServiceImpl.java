package com.winchannel.traceability.business.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.commons.domain.user.dto.CustomerInfoDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.business.mapper.BaseCustomerInfoMapper;
import com.winchannel.traceability.business.service.BaseCustomerInfoService;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-14
 */
@Service
@Slf4j
public class BaseCustomerInfoServiceImpl extends ServiceImpl<BaseCustomerInfoMapper, CustomerInfo> implements BaseCustomerInfoService {

    @Resource
    UserInfoService userInfoService;
    @Override
    public ResponseResult getPageList(CustomerInfoDto customerInfoDto) {
        log.info("BaseCustomerInfoServiceImpl-getPageList请求: " + customerInfoDto);
        return userInfoService.getCustomerInfoListPage(customerInfoDto);
    }
}
