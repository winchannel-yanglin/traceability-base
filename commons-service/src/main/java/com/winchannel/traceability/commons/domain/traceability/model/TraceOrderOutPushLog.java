package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Auther: zwq
 * @Date: 2024/08/29/17:27
 * @Description:出库完成推送记录表
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_order_out_push_log")
public class TraceOrderOutPushLog implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键自增ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "订单编号")
    private String orderNo;

    @ApiModelProperty(value = "操作类型")
    private String transType;

    @ApiModelProperty(value = "发货时间")
    private String submitShipGoodsDate;

    @ApiModelProperty(value = "取消时间")
    private String cancelDate;

    @ApiModelProperty(value = "响应编码")
    private String code;

    @ApiModelProperty(value = "响应消息")
    private String msg;

    @ApiModelProperty(value = "推送成功标识（0：待推送；1：推送成功；2：推送失败）")
    private String successFlag;

    @ApiModelProperty(value = "创建时间")
    private Date created;

    @ApiModelProperty(value = "修改时间")
    private Date updated;
}
