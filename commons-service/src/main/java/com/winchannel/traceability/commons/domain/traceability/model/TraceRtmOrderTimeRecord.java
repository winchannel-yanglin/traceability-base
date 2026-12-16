package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableField;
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
@TableName("trace_rtm_order_time_record")
public class TraceRtmOrderTimeRecord extends Base implements Serializable {
    @ApiModelProperty(value = "订单号")
    private String orderCode;
    @ApiModelProperty(value = "RTM确认时间")
    private String orderConfirmationTime;
    @ApiModelProperty(value = "RTM发货时间")
    private String orderShipmentTime;
    @ApiModelProperty(value = "RTM送达时间")
    private String orderDeliveryTime;
    @ApiModelProperty(value = "零售商名称")
    private String storeName;
    @ApiModelProperty(value = "订单总数")
    private String quantity;
    @ApiModelProperty(value = "零售商sapCode")
    private String relCode;
    @ApiModelProperty(value = "服务商sapCode")
    private String spCode;
    @ApiModelProperty(value = "打印标识  无记录 1  有记录 2")
    @TableField(exist = false)
    private String printType = "1";
    @ApiModelProperty(value = "订单类型 gy-固特异  cooper-固铂 longtail-固特异长尾")
    private String orderCategory;
    @ApiModelProperty(value = "仓库编码")
    private String cdcCode;

    @ApiModelProperty(value = "订单来源")
    private String orderSource;

    @ApiModelProperty(value = "DO单号")
    private String rtmDelivVbeln;
}