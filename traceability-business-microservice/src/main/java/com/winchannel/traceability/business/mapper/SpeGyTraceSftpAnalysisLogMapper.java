package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSftpAnalysisLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * SFTP主数据文件解析记录日志表 Mapper
 * </p>
 *
 * @author zwq
 * @since 2025-07-07
 */
@Mapper
public interface SpeGyTraceSftpAnalysisLogMapper extends BaseMapper<SpeGyTraceSftpAnalysisLog> {

    /**
     * 批量插入
     * @param sftpAnalysisLogs
     * @return
     */
    int insertBatch(@Param("list") List<SpeGyTraceSftpAnalysisLog> sftpAnalysisLogs);

    /**
     * 根据ID查询解析日志
     * @param id
     * @return
     */
    SpeGyTraceSftpAnalysisLog selectSftpAnalysisLogById(@Param("id") String id);

    /**
     *
     * @param sftpAnalysisLog
     * @return
     */
	int updateSftpAnalysisLogById(SpeGyTraceSftpAnalysisLog sftpAnalysisLog);

    /**
     * 插入单条
     * @param sftpAnalysisLog
     * @return
     */
	int insertOne(@Param("item") SpeGyTraceSftpAnalysisLog sftpAnalysisLog);

}
