package com.winchannel.traceability.basis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author liuhaowen
 * @since 2021-05-12
 */
@Mapper
public interface CustomerInfoMapper extends BaseMapper<CustomerInfo> {

    CustomerInfo getSpDetailsByrtmPlant(@Param("rtmPlant") String rtmPlant);


    //@Select("select *  from base_customer_info ${ew.customSqlSegment}")
    List<String> listCustomerInfo(@Param("custType")String custType);
}
