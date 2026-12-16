package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_trans")
public class TraceTrans  implements Serializable {

    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "transId")
    @TableId(value = "trans_id", type = IdType.AUTO)
    private Integer transId;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "条形码")
    private String beadBarcode;
    @ApiModelProperty(value = "SAP Customer Number")
    private String sapCustno;
    @ApiModelProperty(value = "客户类型:SP/DIST/RTL")
    private String custType;
    @ApiModelProperty(value = "名称")
    private String custName;
    @ApiModelProperty(value = "in/out出入标识")
    private String transType;
    @ApiModelProperty(value = "endCust")
    private String endCust;
    @ApiModelProperty(value = "时间戳")
    private String timeStamp;
    @ApiModelProperty(value = "时区")
    private String timeZone;
    @ApiModelProperty(value = "订单编号")
    private String orderNo;
    @ApiModelProperty(value = "SAP Material Number")
    private String skuCode;
    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createdTime;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    private String createdBy;
    @ApiModelProperty(value = "修改时间")
    @TableField(fill = FieldFill.UPDATE)
    private Date updatedTime;
    @ApiModelProperty(value = "修改人")
    @TableField(fill = FieldFill.UPDATE)
    private String updatedBy;
    @ApiModelProperty(value = "删除标识")
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer isDeleted;
    @ApiModelProperty(value = "版本")
    @Version
    @TableField(fill = FieldFill.INSERT)
    private Integer version;
    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;
    @ApiModelProperty(value = "SAP发货单")
    private String gyDoNumber;

    @ApiModelProperty(value = "绑定类型 0非绑定 1CDC绑定 2SP绑定")
    private Integer linkType;
    @ApiModelProperty(value = "仓库名称")
    private String customerGpsFactoryName;

    @ApiModelProperty(value = "逐条取消类型:溯源的操作类型 1-整单退货/2-逐条退货/3-21天自动退货/4-售后退货")
    private String refundTraceOptype;
}
