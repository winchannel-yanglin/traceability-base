package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCode;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author lijiasen
 * @since 2021-06-02
 */
@Mapper
public interface TraceMdmQrCodeRecordMapper extends BaseMapper<TraceMdmQrCodeRecord> {

    int insertBatch(@Param("list") List<TraceMdmQrCodeRecord> traceTransList);

    List<TraceMdmQrCodeRecord> selectByCreated();

}
