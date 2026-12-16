package com.winchannel.traceability.commons.domain.traceability.vo;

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
public class MasterDataDetailsVo {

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

    @ApiModelProperty(value = "拣配")
    private Integer cscnNum;
}
