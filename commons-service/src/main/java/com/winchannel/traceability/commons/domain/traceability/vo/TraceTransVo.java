package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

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
@Data
public class TraceTransVo implements Serializable {

    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "transId")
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
    private Date createdTime;
    @ApiModelProperty(value = "创建人")
    private String createdBy;
    @ApiModelProperty(value = "修改时间")
    private Date updatedTime;
    @ApiModelProperty(value = "修改人")
    private String updatedBy;
    @ApiModelProperty(value = "删除标识")
    private Integer isDeleted;
    @ApiModelProperty(value = "版本")
    private Integer version;
    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;
    @ApiModelProperty(value = "SAP发货单")
    private String gyDoNumber;

    @ApiModelProperty(value = "绑定类型 0非绑定 1CDC绑定 2SP绑定")
    private Integer linkType;
    @ApiModelProperty(value = "客户类型名称")
    private String custTypeName;
    @ApiModelProperty(value = "出入库类型名称")
    private String transTypeName;
    @ApiModelProperty(value = "门店名称")
    private String storeName;

    @ApiModelProperty(value = "门店名称")
    private String storeType = "门店";

    @ApiModelProperty(value = "服务商仓库名称")
    private String customerGpsFactoryName;
}
