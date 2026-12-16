package com.winchannel.traceability.commons.domain.traceability.model;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
@TableName("trace_mdm_qr_code")
public class TraceMdmQrCode extends Base implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "条形码")
    private String beadBarcode;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "备用标签")
    private String replacementQrCode;
    @ApiModelProperty(value = "SAP发货单")
    private String gyDoNumber;
    @ApiModelProperty(value = "CDC装箱清单")
    private String groupingQrCode;
    @ApiModelProperty(value = "sap物料编码")
    private String sapMaterialNumber;
    @ApiModelProperty(value = "时间戳")
    private String timestamp;
    @ApiModelProperty(value = "时区")
    private String timeZone;
    @ApiModelProperty(value = "完成标志")
    private String completeFlag;
    @ApiModelProperty(value = "用不到-备用 B2B订单编码")
    private String orderCode;
    @ApiModelProperty(value = "服务商编码")
    private String spCode;
    @ApiModelProperty(value = "服务商名称")
    private String spName;
    @ApiModelProperty(value = "数据来源")
    private String source;
    @ApiModelProperty(value = "skuCode")
    private String skuCode;
    @ApiModelProperty(value = "积分标识 默认1无 2有")
    private String integralFlag;
    @ApiModelProperty(value = "DOT")
    private String productionWeek;
    @ApiModelProperty(value = "订单状态")
    private String orderStatus;
    @ApiModelProperty(value = "串货标识")
    private String collusionFlag;
    @ApiModelProperty(value = "rel串货标识")
    private String relCollusionFlag;
    @ApiModelProperty(value = "订单类型 0 默认 1长尾 2京东 3天猫 4天猫养车")
    private String orderType;
    @ApiModelProperty(value = "sap同步的字段（卖出方code）")
    private String soldTo;
    @ApiModelProperty(value = "sap同步的字段(rtm订单号)")
    private String rtmOrder;
    @ApiModelProperty(value = "sap同步的字段(rtm订单号状态)")
    private String rtmStatus;
}
