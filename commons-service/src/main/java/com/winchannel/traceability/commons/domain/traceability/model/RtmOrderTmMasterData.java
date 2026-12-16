package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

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
@TableName(value = "rtm_order_tm_master_data")
@Getter
@Setter
public class RtmOrderTmMasterData implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 发货单号
     */
    private String gyDoNumber;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单确认时间(揽收时间)
     */
    private String orderConfirmationTime;

    /**
     * 订单出库时间
     */
    private String orderDeliveryTime;

    /**
     * rtm订单状态：2 - 已取消
     */
    private String orderStatus;

    /**
     * 订单sku数量
     */
    private String skuNum;

    /**
     * 订单总轮胎数量
     */
    private String orderNum;

    /**
     * 订单类型 :1天猫
     */
    private String orderType;

    /**
     * 出库方式 1 app端(默认) 2 pc端
     */
    private String orderIssueType;

    /**
     * 创建时间
     */
    private Date createdTime;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date updatedTime;

    /**
     * 修改时间
     */
    private String updatedBy;

    /**
     * 是否删除0：未删除（默认）；1已删除
     */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer isDeleted;

    /**
     * 版本
     */
    private Integer version;

    /**
     * 服务商编码
     */
    private String spCode;

    /**
     * 服务商名称
     */
    private String spName;

    /**
     * 出库标识 1未出库  2已出库
     */
    private String outFlag;

    /**
     * 数据来源：cdc_rdc_link；warehouse_link
     */
    private String source;

    /**
     * 二级订单状态：已揽收-待取消-21；已发货-待取消-22；已送达-待取消-23；待取消-已送达-24；待取消-门店取货成功-14；待取消-仓库退货失败-15；待取消-仓库取货成功-16；天猫待取消-28；天猫已取消-29
     */
    private String secondLevelOrderStatus;

    /**
     * 仓库编码
     */
    private String cdcCode;

    /**
     * 门店编码
     */
    private String relCode;

    /**
     * 门店名称
     */
    private String relName;


}
