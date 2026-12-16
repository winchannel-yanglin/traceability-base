package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class GetRestTemplateByCustCodeDto {
    @NotNull(message = Constant.MESSAGE.CODE_2045)
    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;
    @ApiModelProperty(value = "sapCode")
    private String sapCode;
    @ApiModelProperty(value = "订单状态")
    private String orderStatus;
    @ApiModelProperty(value = "订单类型")
    private String orderCategory;
    @ApiModelProperty(value = "退货类型：1：逐条退单；2整体退单（退货数据专用）默认1")
    private String returnType = "1";
    @ApiModelProperty(value = "订单号")
    private String orderNo ;

}
