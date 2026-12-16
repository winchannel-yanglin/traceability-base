package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author zwq
 * 售后退货订单DTO
 * @Date 2024/6/30
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CdcAfterSaleReturnDto {

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "条形码")
    private String barCode;

}
