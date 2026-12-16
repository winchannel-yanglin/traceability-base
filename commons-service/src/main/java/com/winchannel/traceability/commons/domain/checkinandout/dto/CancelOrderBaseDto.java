package com.winchannel.traceability.commons.domain.checkinandout.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "取消订单扫描传入的参数")
public class CancelOrderBaseDto implements Serializable {

    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "条形码")
    private String barCode;

    @ApiModelProperty(value = "退货订单列表所有订单")
    @NotNull(message = "订单号不能为空")
    private String orderNo;

}
