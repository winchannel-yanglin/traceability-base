package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmProduct;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
@Mapper
public interface TraceMdmProductMapper extends BaseMapper<TraceMdmProduct> {
    List<TraceMdmProduct> getTraceMdmProductList();

    int updateProdNameByProdCode(TraceMdmProduct traceMdmProduct);
}
