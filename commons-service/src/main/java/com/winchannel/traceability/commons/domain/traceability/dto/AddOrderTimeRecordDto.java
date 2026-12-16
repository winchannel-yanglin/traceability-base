package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AddOrderTimeRecordDto {
    @NotBlank(message = "订单号不可为空")
    @ApiModelProperty(value = "订单号")
    private String orderCode;
    @ApiModelProperty(value = "RTM确认时间")
    private String orderConfirmationTime;
    @ApiModelProperty(value = "RTM发货时间")
    private String orderShipmentTime;
    @ApiModelProperty(value = "RTM送达时间")
    private String orderDeliveryTime;
    @ApiModelProperty(value = "零售商名称")
    private String storeName;
    @ApiModelProperty(value = "订单总数")
    private String quantity;
    @ApiModelProperty(value = "零售商sapCode")
    private String relCode;
    @ApiModelProperty(value = "服务商sapCode")
    private String spCode;
    @ApiModelProperty(value = "订单类型 gy-固特异  cooper-固铂 longtail-固特异长尾")
    private String orderCategory;
    @ApiModelProperty(value = "仓库编码")
    private String cdcCode;

    @ApiModelProperty(value = "订单来源")
    private String orderSource;

    @ApiModelProperty(value = "DO单号")
    private String rtmDelivVbeln;


}
