package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SelectRtmOrderMasterDataList extends PageInfo {
    @ApiModelProperty(value = "发货单号")
    private String gyDoNumber;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "rtm订单状态 " +
            "1 - 未确认\n" +
            "2 - 已取消\n" +
            "3 - 支付成功\n" +
            "4 - 支付失败\n" +
            "5 - 待支付\n" +
            "6 - 已确认发货(待送货完成)\n" +
            "7 - 已收货\n" +
            "9 - 已送货\n" +
            "11 - 已关闭")
    private String orderStatus;
}
