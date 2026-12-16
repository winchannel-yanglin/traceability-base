package com.winchannel.traceability.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncQrcodeRec;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @Auther: 你的名字
 * @Date: 2021/06/01/18:27
 * @Description:
 */
@Mapper
public interface SpeGyTraceSyncQrcodeRecMapper extends BaseMapper<SpeGyTraceSyncQrcodeRec> {
        void save(SpeGyTraceSyncQrcodeRec speGyTraceSyncQrcodeRec);

        /**
         * 查询待同步的二维码主数据（差集），按 ID 倒序取前 limit 条。
         * 必须带 limit 分批：全量数据可达 80 万+，一次性加载 + 逐条查库会拖死调度线程。
         */
        List<SpeGyTraceSyncQrcodeRec> queryRecData(@Param("limit") int limit);

        Integer getSyncNumByDate(@Param("startTime") String startTime, @Param("endTime")String endTime);

        List<SpeGyTraceSyncQrcodeRec> getByQrcode(@Param("qrcode") String qrcode);
}
