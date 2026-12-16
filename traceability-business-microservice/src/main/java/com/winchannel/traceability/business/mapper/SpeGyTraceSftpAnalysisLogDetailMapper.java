package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSftpAnalysisLog;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSftpAnalysisLogDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * SFTP主数据文件解析记录日志明细表 Mapper
 * </p>
 *
 * @author zwq
 * @since 2025-07-07
 */
@Mapper
public interface SpeGyTraceSftpAnalysisLogDetailMapper extends BaseMapper<SpeGyTraceSftpAnalysisLogDetail> {

    /**
     * 批量插入
     * @param sftpAnalysisLogDetails
     * @return
     */
    int insertBatch(@Param("list") List<SpeGyTraceSftpAnalysisLogDetail> sftpAnalysisLogDetails);


    /**
     * 插入单条
     * @param sftpAnalysisLogDetail
     * @return
     */
	int insertOne(@Param("item") SpeGyTraceSftpAnalysisLogDetail sftpAnalysisLogDetail);

}
