package com.winchannel.traceability.commons.domain.checkinandout.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-17
 */
@Data
public class CheckInAndOutVo {
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "条形码")
    private String barCode;
    @ApiModelProperty(value = "产品名城")
    private String prodName;
    @ApiModelProperty(value = "skuCode")
    private String skuCode;
    @ApiModelProperty(value = "全量二维码(只有使用条形码带出绑定关系的时候使用!)")
    private String completelyQrCode;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    // 不使用（出缓存外）
    @ApiModelProperty(value = "记录id",hidden = true)
    private Integer transId;
}
