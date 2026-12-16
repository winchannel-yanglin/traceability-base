package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class PcWaitingCancelOrderDto  implements Serializable {
    @NotBlank(message = Constant.MESSAGE.CODE_2068)
    @ApiModelProperty(value = "订单编号")
    private String orderNo;
    /**
     * 请求来源 pc;rtm
     */
    private String requestSource="pc";
}
