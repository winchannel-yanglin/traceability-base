package com.winchannel.traceability.business.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 会议约定：备注「任务删除重复数据+索引优化」表的日常去重。
 * 软删表保留同键最大 id；hash 无软删字段，物理删除多余行。
 */
@Mapper
public interface UniqueDataCleanupMapper {

    int softDeleteProdMaterialDup(@Param("updatedBy") String updatedBy);

    int softDeleteLableQrcodeDup(@Param("updatedBy") String updatedBy);

    int softDeleteLablePatternDup(@Param("updatedBy") String updatedBy);

    int softDeleteMdmProductDup(@Param("updatedBy") String updatedBy);

    int softDeleteMdmQrCodeComboDup(@Param("updatedBy") String updatedBy);

    int hardDeleteQrCodeHashDup();

    int countProdMaterialDup();

    int countLableQrcodeDup();

    int countLablePatternDup();

    int countMdmProductDup();

    int countMdmQrCodeComboDup();

    int countQrCodeHashDup();
}
