package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.TraceProdMaterialOevsrp;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TraceProdMaterialOeVsRpMapper extends BaseMapper<TraceProdMaterialOevsrp> {

    @Insert(value = "<script>  " +
            "insert into  trace_prod_material_oevsrp (sap_oe_code, rp_code,is_deleted,created_time,created_by) values" +
            " <foreach collection='list' item='item' index='index' separator=','> " +
            "(" +
            " #{item.sapOeCode}, #{item.rpCode}, #{item.isDeleted}, #{item.createdTime}, #{item.createdBy}" +
            ")" +
            "</foreach>" +
            "</script>"
    )
    int insertBatch(@Param("list") List<TraceProdMaterialOevsrp> traceProdMaterial);

}