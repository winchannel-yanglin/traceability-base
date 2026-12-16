package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("rtm_order_master_data_details")
public class RtmOrderMasterDataDetails extends Base implements Serializable {

    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "发货单号")
    private String gyDoNumber;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "sku编码")
    private String skuCode;
    @ApiModelProperty(value = "sku描述")
    private String skuName;
    @ApiModelProperty(value = "下单sku数量")
    private String skuNum;
}