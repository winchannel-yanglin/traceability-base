package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @Auther: ly
 * @Date: 2022/02/  14/14:16
 * @Description: TODO
 */
@Data
public class CrmWsOrderScanDto implements Serializable {
    private static final long serialVersionUID = -5758316907804193040L;

    @ApiModelProperty(value = "订单编号")
    private String orderNo;

    @ApiModelProperty(value = "扫码数量")
    private Integer scanNum;

    @ApiModelProperty(value = "修改人")
    private String updatedBy;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "修改时间")
    private Date updated;

    @ApiModelProperty(value = "创建时间")
    private Date created;
}
