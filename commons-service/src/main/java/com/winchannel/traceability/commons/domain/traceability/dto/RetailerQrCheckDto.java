package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 门店校验qrCode
 * @date 2021/6/1914:01
 */
@Data
public class RetailerQrCheckDto {

    @NotBlank(message = "qrCode is null")
    @ApiModelProperty(value = "二维码")
    private List<String> qrCode;

    @ApiModelProperty(value = "订单编码")
    private String orderNo;

    @ApiModelProperty(value = "类型")
    private String transType;

}
