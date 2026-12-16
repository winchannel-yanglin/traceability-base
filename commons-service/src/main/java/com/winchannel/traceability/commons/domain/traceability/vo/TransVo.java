package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: ly
 * @Date: 2022/01/  12/17:42
 * @Description: TODO
 */
@Data
public class TransVo implements Serializable {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "订单编号")
    private String orderNo;
    @ApiModelProperty(value = "实际数量")
    private Integer skuNum;
}
