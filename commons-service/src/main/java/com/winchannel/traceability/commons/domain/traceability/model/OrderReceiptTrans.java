package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 订单收货标识表(新增请求SAP收货请求唯一标识)
 * @author zwq
 * @since 2024-01-04
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("order_receipt_trans")
public class OrderReceiptTrans implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "transId")
    @TableId(value = "trans_id")
    private Long transId;

    @ApiModelProperty(value = "SAP发货单")
    private String gyDoNumber;

    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createdTime;

}
