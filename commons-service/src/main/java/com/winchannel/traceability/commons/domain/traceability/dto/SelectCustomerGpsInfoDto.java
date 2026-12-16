package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class SelectCustomerGpsInfoDto implements Serializable {

    /**
     * 服务商SAP编码
     */
    /*@ApiModelProperty(value = "服务商SAP编码")
    private String spSapId;*/


    /**
     * 订单编码
     */
    @ApiModelProperty(value = "订单编码")
    private String orderNo;


}
