package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author dyq
 * @since 2022-10-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel(value = "天猫订单返回的vo")
public class RtmOrderTmMasterDataVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * 发货单号
     */
    @ApiModelProperty(value = "发货单号")
    private String gyDoNumber;

    /**
     * 订单号
     */
    @ApiModelProperty(value = "订单号")
    private String orderNo;

    /**
     * 订单确认时间(揽收时间)
     */
    @ApiModelProperty(value = "订单确认时间(揽收时间)")
    private String orderConfirmationTime;

    /**
     * 订单出库时间
     */
    @ApiModelProperty(value = "订单出库时间")
    private String orderDeliveryTime;

    /**
     * rtm订单状态：2 - 已取消
     */

    @ApiModelProperty(value = "rtm订单状态：2 - 已取消")
    private String orderStatus;

    /**
     * 订单sku数量
     */
    @ApiModelProperty(value = "订单sku数量")
    private String skuNum;

    /**
     * 订单总轮胎数量
     */

    @ApiModelProperty(value = "订单总轮胎数量")
    private String orderNum;

    /**
     * 天猫待取消-28；天猫已取消-29
     */
    @ApiModelProperty(value = "订单总轮胎数量")
    private String secondLevelOrderStatus;

}
