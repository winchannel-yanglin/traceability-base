package com.winchannel.traceability.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncQrcodeVer;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Auther: 你的名字
 * @Date: 2021/06/01/18:28
 * @Description:
 */
@Mapper
public interface SpeGyTraceSyncQrcodeVerMapper extends BaseMapper<SpeGyTraceSyncQrcodeVer> {
    void save(SpeGyTraceSyncQrcodeVer speGyTraceSyncQrcodeVer);

    List<SpeGyTraceSyncQrcodeVer> queryVerData();
}
