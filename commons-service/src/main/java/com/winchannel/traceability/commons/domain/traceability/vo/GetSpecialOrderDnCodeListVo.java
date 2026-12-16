package com.winchannel.traceability.commons.domain.traceability.vo;

import com.winchannel.traceability.commons.domain.traceability.model.RtmOrderMasterDataDetails;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetSpecialOrderDnCodeListVo {
    @ApiModelProperty(value = "发货单号")
    private String gyDoNumber;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "订单详情")
    private List<RtmOrderMasterDataDetails> list;
    @ApiModelProperty(value = "门店编码")
    private String relCode;

}
