package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/6/2114:28
 */
@Data
public class RetailerCheckVo implements Serializable {

    @ApiModelProperty(value = "二维码编码")
    private String qrCode;

    @ApiModelProperty(value = "sku编码")
    private String skuCode;

    @ApiModelProperty(value = "sku名称")
    private String skuName;
}
