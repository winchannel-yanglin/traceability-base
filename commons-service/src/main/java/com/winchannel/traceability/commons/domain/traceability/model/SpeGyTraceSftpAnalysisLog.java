package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * SFTP主数据文件解析日记记录表
 * </p>
 *
 * @author zwq
 * @since 2025-07-07
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("spe_gy_trace_sftp_analysis_log")
public class SpeGyTraceSftpAnalysisLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键id")
    private String id;
    @ApiModelProperty(value = "解析文件类型")
    private String analysisFileType;
    @ApiModelProperty(value = "文件名称")
    private String fileName;
    @ApiModelProperty(value = "是否存在错误数据（1：是；0：否）")
    private String isExistErrorData = "0";
    @ApiModelProperty(value = "解析总条数")
    private int totalAnalysisCount = 0;
    @ApiModelProperty(value = "解析成功条数")
    private int successAnalysisCount = 0;
    @ApiModelProperty(value = "解析失败条数")
    private int failAnalysisCount = 0;
    @ApiModelProperty(value = "创建时间")
    private Date createdTime;
    @ApiModelProperty(value = "更新时间")
    private Date updatedTime;

}
