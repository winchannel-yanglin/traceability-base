package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class UpdateCustomerGpsByIdDto {
    @NotNull(message = Constant.MESSAGE.CODE_2065)
    @ApiModelProperty(value = "id")
    private Integer id;
    @NotBlank(message = Constant.MESSAGE.CODE_2066)
    @ApiModelProperty(value = "经纬度")
    private String gps;

    @ApiModelProperty(value = "仓库名称")
    private String factoryName;

    @ApiModelProperty(value = "仓库地址")
    private String factoryAddress;

    @ApiModelProperty(value = "仓库类型：1:主仓；2分仓：门店默认主仓")
    private String factoryType = "1";
    @ApiModelProperty(value = "仓库权限类型：1:出入库；2：出库：3入库，仓库权限默认1")
    private String permissionType;

    /*@ApiModelProperty(value = "sp/门店编码")
    private String custCode;
    */
    @ApiModelProperty(value = "经度")
    private String gpsLon;
    @ApiModelProperty(value = "维度")
    private String gpsLat;

    @ApiModelProperty(value = "sp/门店名称")
    private String custName;

    @ApiModelProperty(value = "门店类型")
    private String relType;

    @ApiModelProperty(value = "上级编码")
    private String parentCode;

    @ApiModelProperty(value = "是否允许关联：1:开启；2：关闭（针对服务商）")
    private String isAllowRelevance;

    @ApiModelProperty(value = "是否允许替换：1:开启；2：关闭（针对服务商）")
    private String isAllowReplace;

}
