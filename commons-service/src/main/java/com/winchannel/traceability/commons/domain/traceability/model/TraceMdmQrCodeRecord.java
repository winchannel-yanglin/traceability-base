package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 
 * </p>
 *
 * @author lijiasen
 * @since 2021-06-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="trace_mdm_qr_code_record", description="")
public class TraceMdmQrCodeRecord extends Base implements Serializable {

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


}
