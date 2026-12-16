package com.winchannel.traceability.basis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.basis.mapper.CustomerInfoMapper;
import com.winchannel.traceability.basis.service.CustomerInfoService;
import com.winchannel.traceability.commons.domain.user.dto.CustomerInfoDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/5/1216:58
 */
@Service
public class CustomerInfoServiceImpl extends ServiceImpl<CustomerInfoMapper, CustomerInfo> implements CustomerInfoService {
    @Override
    public CustomerInfo getCustomerInfoByCustCode(String custCode) {
        QueryWrapper infoQueryWrapper = new QueryWrapper();
        infoQueryWrapper.in("cust_code", custCode);
        return this.baseMapper.selectOne(infoQueryWrapper);
    }

    @Override
    public ResponseResult getCustomerInfoListPage(CustomerInfoDto customerInfoDto) {
        Page<CustomerInfo> page = new Page(customerInfoDto.getPageNum(), customerInfoDto.getPageSize());
        QueryWrapper queryWrapper = new QueryWrapper();
        if (StringUtils.isNotBlank(customerInfoDto.getCustType())) {
            queryWrapper.like("cust_type", customerInfoDto.getCustType());
        }
        Page page1 = this.baseMapper.selectPage(page, queryWrapper);
        return new ResponseResult(page1);
    }

    @Override
    public List<CustomerInfo>  getCustomerInfoByParentCode(String custCode){
        QueryWrapper infoQueryWrapper = new QueryWrapper();
        infoQueryWrapper.in("parent_code", custCode);
        infoQueryWrapper.in("cust_type", "REL");
        return this.baseMapper.selectList(infoQueryWrapper);
    }

    @Override
    public CustomerInfo getSpDetailsByrtmPlant(String rtmPlant) {
        return this.baseMapper.getSpDetailsByrtmPlant(rtmPlant);
    }

    @Override
    public List<String> selectList(String custType) {
        return  this.baseMapper.listCustomerInfo(custType);
    }
}
