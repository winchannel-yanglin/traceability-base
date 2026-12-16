package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 
 *
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CustomerGpsDto  implements Serializable {

    // ------------------商户基本信息---------------------
    @ApiModelProperty(value = "custCode")
    @NotNull(message = "custCode不能为空")
    private String custCode;

    @ApiModelProperty(value = "sp/门店名称")
    private String custName;

    @ApiModelProperty(value = "sp/门店类型")
    private String custType;

    @ApiModelProperty(value = "门店传入的参数：经销商的sapCode，若是经销商则为空")
    private String parentCode;

    @ApiModelProperty(value = "门店类型")
    private String relType;

    private Integer id;
    //------------------经纬度基础信息----------------------

    @ApiModelProperty(value = "经度")
    private String gpsLon;

    @ApiModelProperty(value = "维度")
    private String gpsLat;

    @ApiModelProperty(value = "仓库名称")
    private String factoryName;

    @ApiModelProperty(value = "仓库地址")
    @NotNull(message = "仓库地址不能为空")
    private String factoryAddress;

    @ApiModelProperty(value = "仓库类型：1:主仓；2分仓：门店默认主仓")
    private String factoryType = "1";

    @ApiModelProperty(value = "仓库权限类型：1:出入库；2：出库：3入库，仓库默认1")
    private String permissionType;

    @ApiModelProperty(value = "是否允许关联：1:开启；2：关闭（针对服务商）")
    private String isAllowRelevance;

    @ApiModelProperty(value = "是否允许替换：1:开启；2：关闭（针对服务商）")
    private String isAllowReplace;

}
