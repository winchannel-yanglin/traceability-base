package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.RtmOrderMasterData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RtmOrderMasterDataMapper extends BaseMapper<RtmOrderMasterData> {
    int insertBatch(@Param("list") List<RtmOrderMasterData> rtmOrderMasterDataList);

    /**
     * 根据用户custId获取用户code
     * @param custId
     * @return
     */
    List<String> getUserCodeById(@Param("custId") Integer custId);
}