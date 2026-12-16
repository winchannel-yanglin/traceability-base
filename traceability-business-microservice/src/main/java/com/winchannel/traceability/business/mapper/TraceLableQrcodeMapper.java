package com.winchannel.traceability.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.TraceLableQrcode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author liuhaowen
 * @since 2021-08-11
 */
@Mapper
public interface TraceLableQrcodeMapper extends BaseMapper<TraceLableQrcode> {
    List<TraceLableQrcode> getTraceLableQrCodeList(@Param("lableCode") String lableCode, @Param("interceptQrCode") String interceptQrCode);
}
