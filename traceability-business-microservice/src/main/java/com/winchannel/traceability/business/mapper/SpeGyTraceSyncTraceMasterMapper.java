package com.winchannel.traceability.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncTraceMaster;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;


/**
 * @Auther: 你的名字
 * @Date: 2021/06/01/17:30
 * @Description:
 */
@Mapper
public interface SpeGyTraceSyncTraceMasterMapper extends BaseMapper<SpeGyTraceSyncTraceMaster> {
        void save(SpeGyTraceSyncTraceMaster speGyTraceSyncTraceMaster);

        List<SpeGyTraceSyncTraceMaster> querySyncData();

        List<SpeGyTraceSyncTraceMaster> queryOmitJdSyncData();

        Integer getSyncNumByDate(@Param("startTime") String startTime, @Param("endTime")String endTime);

        List<SpeGyTraceSyncTraceMaster> querySyncDataDateDiff(@Param("dateDiffType") Integer dateDiffType);
}
