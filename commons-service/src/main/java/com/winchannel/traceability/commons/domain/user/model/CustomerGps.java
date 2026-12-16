package com.winchannel.traceability.commons.domain.user.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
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
@TableName("base_customer_gps")
public class CustomerGps extends Base implements Serializable {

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

    @ApiModelProperty(value = "仓库权限类型：1:出入库；2：出库：3入库，仓库默认1")
    private String permissionType;

    @ApiModelProperty(value = "是否允许关联：1:开启；2：关闭（针对服务商）")
    private String isAllowRelevance;

    @ApiModelProperty(value = "是否允许替换：1:开启；2：关闭（针对服务商）")
    private String isAllowReplace;
}
