package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "拉取第三方售后退货订单")
@Data
public class PullAfterSaleReturnOrderDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "开始时间(格式 yyyy-MM-dd HH:mm:ss)")
    public Date beginDate;

    @ApiModelProperty(value = "结束时间(格式 yyyy-MM-dd HH:mm:ss)")
    public Date endDate;

    @ApiModelProperty(value = "查询类型，1：查询beginDate当天数据；2：查询beginDate-endDate区间数据")
    public String queryType;

    @ApiModelProperty(value = "订单编号")
    public String orderNo;

}
