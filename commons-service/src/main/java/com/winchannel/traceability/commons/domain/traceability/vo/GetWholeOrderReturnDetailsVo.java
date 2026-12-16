package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetWholeOrderReturnDetailsVo {
   @ApiModelProperty(value = "门店编码")
   private String relCode;
   @ApiModelProperty(value = "门店名称")
   private String relName;
   @ApiModelProperty(value = "订单号")
   private String orderNo;
   @ApiModelProperty(value = "sku集合")
   private List<MasterDataDetailsVo> list;

}
