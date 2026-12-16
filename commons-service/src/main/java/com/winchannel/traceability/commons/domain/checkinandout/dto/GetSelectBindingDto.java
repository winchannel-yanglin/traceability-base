package com.winchannel.traceability.commons.domain.checkinandout.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


@Data
public class GetSelectBindingDto implements Serializable {
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "条形码")
    private String barCode;
    @ApiModelProperty(value = "退单调用标识")
    private String spShip;
    @ApiModelProperty(value = "退货订单列表所有订单")
    private List<String> orderNoList;

    @ApiModelProperty(value = "SAP发货单 仓库校验出库时必须要传,仓库出库校验参数必用")
    private String dnCode;

    // -----------------缓存使用-------------------------
    @ApiModelProperty(value = "skuCodeList")
    private List<String> skuCodeList;

}
