package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_sp_transfer_record")
public class TraceSpTransferRecord  extends Base implements Serializable {
    @ApiModelProperty(value = "发货时间")
    private String timeStamp;
    @ApiModelProperty(value = "发货仓库")
    private String outRtmPlant;
    @ApiModelProperty(value = "发货服务商")
    private String spOutCustName;
    @ApiModelProperty(value = "SAP发货单号")
    private String gyDoNumber;
    @ApiModelProperty(value = "SKU编码")
    private String skuCode;
    @ApiModelProperty(value = "轮胎描述")
    private String skuName;
    @ApiModelProperty(value = "SAP发货数量")
    private String qrOutSkuNum;
    @ApiModelProperty(value = "扫码发货数量")
    private String spOutSkuNum;
    @ApiModelProperty(value = "扫码完成标识")
    private String scanCodeFlag;
    @ApiModelProperty(value = "收货时间")
    private String inTimeStamp;
    @ApiModelProperty(value = "收货仓库")
    private String inRtmPlant;
    @ApiModelProperty(value = "收货服务商")
    private String inCustName;
    @ApiModelProperty(value = "收货数量")
    private String spInSkuNum;
    @ApiModelProperty(value = "最新维护时间")
    private String maintenanceTime;
    @ApiModelProperty(value = "最新维护方式")
    private String updatedType;
}