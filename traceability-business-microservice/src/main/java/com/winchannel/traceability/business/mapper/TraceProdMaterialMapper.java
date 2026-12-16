package com.winchannel.traceability.business.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.winchannel.traceability.commons.domain.traceability.model.TraceProdMaterial;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/6/179:27
 */
@Mapper
public interface TraceProdMaterialMapper extends BaseMapper<TraceProdMaterial> {

    int insertBatch(@Param("list") List<TraceProdMaterial> traceProdMaterial);

    List<TraceProdMaterial> selectMaterialNo();

    Integer getImpSyncNumByDate(@Param("startTime") String startTime, @Param("endTime")String endTime);

    Integer getDomSyncNumByDate(@Param("startTime") String startTime, @Param("endTime")String endTime);

    List<TraceProdMaterial> selectListByWrapper(@Param(Constants.WRAPPER) Wrapper<TraceProdMaterial> traceProdMaterial);

    Integer selectALLCount(@Param(Constants.WRAPPER) Wrapper<TraceProdMaterial> traceProdMaterial);
}
