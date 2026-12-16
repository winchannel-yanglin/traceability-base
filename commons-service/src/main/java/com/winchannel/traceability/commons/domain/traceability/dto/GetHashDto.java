package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetHashDto {

    @ApiModelProperty(value = "版本")
    private String version;

    @ApiModelProperty(value = "国家")
    private String saleCountry;

    @ApiModelProperty(value = "二维码")
    private String qrCode;
}
