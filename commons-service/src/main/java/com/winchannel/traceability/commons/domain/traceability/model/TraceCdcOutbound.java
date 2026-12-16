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
@TableName("trace_cdc_outbound")
public class TraceCdcOutbound extends Base implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "条形码")
    private String beadBarcode;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "备用标签")
    private String replacementQrCode;
    @ApiModelProperty(value = "SAP发货单")
    private String gyDoNumber;
    @ApiModelProperty(value = "SAP发货单")
    private String groupingQrCode;
    @ApiModelProperty(value = "sap物料编码")
    private String sapMaterialNumber;
    @ApiModelProperty(value = "时间戳")
    private String timestamp;
    @ApiModelProperty(value = "时区")
    private String timeZone;
    @ApiModelProperty(value = "完成标志")
    private String completeFlag;
    @ApiModelProperty(value = "服务商编码")
    private String spCode;
    @ApiModelProperty(value = "服务商名称")
    private String spName;


}
