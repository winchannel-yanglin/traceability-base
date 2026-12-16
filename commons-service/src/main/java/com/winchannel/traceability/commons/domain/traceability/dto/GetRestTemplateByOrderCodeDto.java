package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class GetRestTemplateByOrderCodeDto {
    @NotNull(message = Constant.MESSAGE.CODE_2045)
    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;
    @NotBlank(message = Constant.MESSAGE.CODE_2068)
    @ApiModelProperty(value = "订单编号")
    private String orderNo;
    @NotBlank(message = Constant.MESSAGE.CODE_2069)
    @ApiModelProperty(value = "订单Id")
    private String orderId;

}
