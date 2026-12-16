package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_mdm_operation_record")
public class TraceMdmOperationRecord  extends Base implements Serializable {
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "零售商名称")
    private String retailerName;
    @ApiModelProperty(value = "订单总条数")
    private String quantity;
    @ApiModelProperty(value = "条码")
    private String beadBarcode;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "SKU编号")
    private String skuCode;
    @ApiModelProperty(value = "SKU描述")
    private String skuName;
    @ApiModelProperty(value = "是否成功 1 成功  2失败")
    private String successFlag;
    @ApiModelProperty(value = "失败原因")
    private String failDescribe;
    @ApiModelProperty(value = "截取的qr编码")
    private String interceptQrCode;
    @ApiModelProperty(value = "服务商编码")
    private String spCode;
    @ApiModelProperty(value = "服务商名称")
    private String spName;
    @ApiModelProperty(value = "插入时间")
    private String saveTime;
    @ApiModelProperty(value = "sku数量")
    private String skuNum;

}