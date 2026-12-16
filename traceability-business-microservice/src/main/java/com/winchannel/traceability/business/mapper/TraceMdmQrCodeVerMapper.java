package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeVer;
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
public interface TraceMdmQrCodeVerMapper extends BaseMapper<TraceMdmQrCodeVer> {
    int insertBatch(@Param("list")List<TraceMdmQrCodeVer> traceMdmQrCodeVerList);
}
