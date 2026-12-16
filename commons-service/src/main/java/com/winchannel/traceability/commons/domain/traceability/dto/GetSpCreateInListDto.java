package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetSpCreateInListDto {

    @ApiModelProperty(value = "SAP发货单")
    private String dnCode;
    @ApiModelProperty(value = "产品名称")
    private String skuName;
    @ApiModelProperty(value = "skuCode")
    private String skuCode;
    @ApiModelProperty(value = "sku数量")
    private String skuNum;
    @ApiModelProperty(value = "当前sku数量")
    private String skuNums;
    @ApiModelProperty(value = "itemNo")
    private String itemNo;
    @ApiModelProperty(value = "id")
    private Integer id;
    @ApiModelProperty(value = "完成标识")
    private String completeFlag;
    @ApiModelProperty(value = "记录表中sku实际数量")
    private String actualProdNumInteger;

}
