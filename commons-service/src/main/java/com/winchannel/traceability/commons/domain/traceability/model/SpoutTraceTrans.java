package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author dyq
 * @since 2023-02-10
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class SpoutTraceTrans implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "trans_id", type = IdType.AUTO)
    private Double transId;

    @TableField("qr_code")
    private String qrCode;

    /**
     * 转库者转给某一个商户的编码
     */
    @TableField("sap_custno")
    private String sapCustno;

    @TableField("cust_type")
    private String custType;

    /**
     * 转库者转给某一个商户的名称名称
     */
    @TableField("cust_name")
    private String custName;

    @TableField("trans_type")
    private String transType;

    @TableField("time_stamp")
    private String timeStamp;

    @TableField("time_zone")
    private String timeZone;

    @TableField("order_no")
    private String orderNo;

    @TableField("sku_code")
    private String skuCode;

    @TableField("created_time")
    private Date createdTime;

    @TableField("created_by")
    private String createdBy;

    /**
     * 转库操作者名称
     */
    @TableField("create_spname")
    private String createSpname;

    /**
     * 转库者code
     */
    @TableField("create_sp")
    private String createSp;

    @TableField("is_deleted")
//    @TableLogic
    private Integer isDeleted;

    @TableField("version")
    private Double version;

    @TableField("customer_gps_id")
    private Integer customerGpsId;

    @TableField("bead_barcode")
    private String beadBarcode;

    @TableField("gy_do_number")
    private String gyDoNumber;

    /**
     * 绑定类型默认0（不是绑定数据） 1CDC绑定 2 SP绑定
     */
    @TableField("link_type")
    private Integer linkType;

    /**
     * 仓库名称 转库操作者仓库名称
     */
    @TableField("customer_gps_factory_name")
    private String customerGpsFactoryName;

    /**
     * 退货类型：1-整单退货/2-逐条退货/3-21天自动退货
     */
    @TableField("refund_trace_optype")
    private String refundTraceOptype;

    /**
     * dot
     */
    @TableField("production_week")
    private String productionWeek;


}
