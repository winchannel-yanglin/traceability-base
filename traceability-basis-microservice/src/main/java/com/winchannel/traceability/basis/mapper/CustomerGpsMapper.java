package com.winchannel.traceability.basis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectCustomerGpsListDto;
import com.winchannel.traceability.commons.domain.traceability.model.BaseCustomerGps;
import com.winchannel.traceability.commons.domain.traceability.vo.SelectCustomerGpsListVo;
import com.winchannel.traceability.commons.domain.user.model.CustomerGps;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/5/1217:03
 */
@Mapper
public interface CustomerGpsMapper extends BaseMapper<CustomerGps> {

    List<SelectCustomerGpsListVo> selectCustomerGpsList(@Param("selectCustomerGpsListDto") SelectCustomerGpsListDto selectCustomerGpsListDto,@Param("custCode")String custCode);

    int customerGpsInsertBatch(@Param("list") List<CustomerGps> customerGpsList);

    IPage<SelectCustomerGpsListVo> selectRelOrSpCustomerGpsList(@Param(value = "page") IPage<SelectCustomerGpsListVo> page, @Param("selectCustomerGpsListDto") SelectCustomerGpsListDto selectCustomerGpsListDto, @Param("list") List<String> spCustomerIdList);

    List<BaseCustomerGps> selectGpsList(@Param("custCode") String custCode, @Param( "custType") String custType, @Param("factoryType") String factoryType);

    int deleteCustomerGpsById(@Param("customerGps")CustomerGps customerGps);
}
