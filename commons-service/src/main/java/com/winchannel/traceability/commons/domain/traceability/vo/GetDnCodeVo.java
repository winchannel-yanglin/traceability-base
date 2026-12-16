package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetDnCodeVo implements java.io.Serializable {
    @ApiModelProperty(value = "产品名称")
    private String skuName;
    @ApiModelProperty(value = "sku数量")
    private String skuNum;
    @ApiModelProperty(value = "skuCode")
    private String skuCode;
}
