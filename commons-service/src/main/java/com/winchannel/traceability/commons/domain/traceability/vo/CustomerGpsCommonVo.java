package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author liuhaowen
 * @since 2021-05-12
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel(value = "门店、服务商查询详情返回vo")
@Builder
public class CustomerGpsCommonVo implements Serializable {

    @ApiModelProperty(value = "sp/门店ID")
    private Integer id;

    @ApiModelProperty(value = "sp/门店ID")
    private Integer custId;

    @ApiModelProperty(value = "经度")
    private String gpsLon;

    @ApiModelProperty(value = "维度")
    private String gpsLat;

    @ApiModelProperty(value = "仓库名称")
    private String factoryName;

    @ApiModelProperty(value = "仓库地址")
    private String factoryAddress;

    @ApiModelProperty(value = "仓库类型：1:主仓；2分仓：门店默认主仓")
    private String factoryType;

    @ApiModelProperty(value = "仓库权限类型：1:出入库；2：出库：3入库，仓库权限默认1")
    private String permissionType;
    // --------服务商信息 --------------------
    @ApiModelProperty(value = "sp/门店编码")
    private String custCode;

    @ApiModelProperty(value = "sp/门店外部编码")
    private String extCode;

    @ApiModelProperty(value = "sp/门店类型")
    private String custType;

    @ApiModelProperty(value = "sp/门店名称")
    private String custName;

    @ApiModelProperty(value = "上级编码")
    private String parentCode;

    @ApiModelProperty(value = "SP和 SHIPTOcode关系")
    private String rtmPlant;

    @ApiModelProperty(value = "门店类型")
    private String relType;

    @ApiModelProperty(value = "是否允许关联：1:开启；2：关闭（针对服务商）")
    private String isAllowRelevance;

    @ApiModelProperty(value = "是否允许替换：1:开启；2：关闭（针对服务商）")
    private String isAllowReplace;
}
