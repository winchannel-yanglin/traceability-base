package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-14
 */
@Mapper
public interface BaseCustomerInfoMapper extends BaseMapper<CustomerInfo> {

}
