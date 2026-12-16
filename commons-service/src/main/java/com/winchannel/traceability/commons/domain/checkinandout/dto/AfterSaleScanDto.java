package com.winchannel.traceability.commons.domain.checkinandout.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 售后退货 单条扫码dto
 */
@Data
public class AfterSaleScanDto implements Serializable {

    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "条形码")
    private String barCode;

}
