package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @author zwq
 * @Description
 * @Date 2022/5/24
 **/
@Data
public class AfterSaleReturnDto extends BasePageRequest {

    @ApiModelProperty(value = "退货类型；4-售后退货")
    private String refundTraceOptType;

    @ApiModelProperty(value = "订单号")
    private String orderNo;


}
