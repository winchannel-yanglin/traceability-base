package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zwq
 * @Description 外运售后退货入参
 * @Date 2024/6/30
 **/

@Data
public class CdcAfterSaleReturnForm {

    @ApiModelProperty(value = "渠道：1:RTM  2: 中外运")
    private Integer channel;

    @ApiModelProperty(value = "售后退货订单信息")
    private List<CdcAfterSaleReturnDto> returnOrders;
}
