package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * SFTP主数据文件解析日记记录明细表
 * </p>
 *
 * @author zwq
 * @since 2025-07-07
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("spe_gy_trace_sftp_analysis_log_detail")
public class SpeGyTraceSftpAnalysisLogDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键自增id")
    private Long id;
    @ApiModelProperty(value = "SFTP解析ID")
    private String sftpAnalysisId;
    @ApiModelProperty(value = "行号")
    private int rowNum;
    @ApiModelProperty(value = "解析异常数据")
    private String analysisRecordInfo;
    @ApiModelProperty(value = "创建时间")
    private Date createdTime;

}
