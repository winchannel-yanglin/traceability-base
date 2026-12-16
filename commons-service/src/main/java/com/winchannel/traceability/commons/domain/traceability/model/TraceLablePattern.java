package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/8/1114:49
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_lable_pattern")
public class TraceLablePattern extends Base implements Serializable {
    @ApiModelProperty(value = "标签编码")
    private String lableCode;

    @ApiModelProperty(value = "花纹英文名称")
    private String patternEnglishName;

    @ApiModelProperty(value = "花纹中文名称")
    private String patternChineseName;

    @ApiModelProperty(value = "花纹描述")
    private String patternDescribe;

    @ApiModelProperty(value = "特征")
    private String patternFasture;

    @ApiModelProperty(value = "未知，excel字段")
    private String patternSct;

    @ApiModelProperty(value = "产品标准号")
    private String patternProdStandards;

    @ApiModelProperty(value = "尺寸")
    private String patternSize;

    @ApiModelProperty(value = "产地")
    private String origin;

    @ApiModelProperty(value = "轮胎SAP编码")
    private String tireSapCode;
}
