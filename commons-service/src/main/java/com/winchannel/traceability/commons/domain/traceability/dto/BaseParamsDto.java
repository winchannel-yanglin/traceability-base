package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 使用该dto继承基本属性
 */
@Data
@ApiModel(value = "请求参数的基础dto")
@Builder
@Accessors
@NoArgsConstructor
@AllArgsConstructor
public class BaseParamsDto extends BasePageRequest {
    @ApiModelProperty(value = "SAP发货单")
    private String dnCode;

    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;

    @ApiModelProperty(value = "定位状态：1：校验开启；2：校验关闭：默认开启" ,hidden = true)
    private String locationStatus ="1";

    @ApiModelProperty(value = "账号类型",hidden = true)
    private String userType;

    @ApiModelProperty(value = "权限类型：1:出入库；2：出库：3:入库")
    private String permissionType;

}
