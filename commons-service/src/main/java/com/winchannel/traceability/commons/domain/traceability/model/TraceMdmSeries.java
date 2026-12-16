package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/2017:23
 */
@Data
@TableName("trace_mdm_series")
public class TraceMdmSeries extends Base implements Serializable {

    @ApiModelProperty(value = "花纹Code")
    private String seriesCode;

    @ApiModelProperty(value = "花纹名称")
    private String seriesName;

    @ApiModelProperty(value = "花纹跳转地址")
    private String seriesUrl;
}
