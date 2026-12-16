package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TraceMdmOperationRecordVo {
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "零售商名称")
    private String retailerName;
    @ApiModelProperty(value = "订单总条数")
    private String quantity;
    @ApiModelProperty(value = "SKU编号")
    private String skuCode;
    @ApiModelProperty(value = "sku数量")
    private String skuNum;
    @ApiModelProperty(value = "失败次数")
    private String failNum;
    @ApiModelProperty(value = "成功次数")
    private String successNum;
}
