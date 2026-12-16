package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeHash;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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
public interface TraceMdmQrCodeHashMapper extends BaseMapper<TraceMdmQrCodeHash> {
    int insertBatch(@Param("list")List<TraceMdmQrCodeHash> traceMdmQrCodeHashList);
    List<TraceMdmQrCodeHash> getByQrCode(@Param("qrCode") String qrCode);
}
