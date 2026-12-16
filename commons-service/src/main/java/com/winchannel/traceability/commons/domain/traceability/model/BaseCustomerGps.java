package com.winchannel.traceability.commons.domain.traceability.model;

import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-31
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "base_customer_gps", description = "")
public class BaseCustomerGps extends Base implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "base_customer_info主键")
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

    @ApiModelProperty(value = "仓库权限类型：1:出入库；2：出库：3入库，仓库默认1")
    private String permissionType;


}
