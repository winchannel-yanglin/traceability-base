package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 门店出库入库vo
 * @date 2021/6/710:38
 */
@Data
public class RetailerDto {

    @ApiModelProperty(value = "用户编码")
    private String custCode;

    @ApiModelProperty(value = "出入标识:in/out")
    private String transType;

    @ApiModelProperty(value = "二维码编码")
    private List<String> qrCode;

    @ApiModelProperty(value = "订单编码")
    private String orderNo;

    @ApiModelProperty(value = "仓库Id")
    private String warehouseId;
}
