package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author dingyanqing
 * @site
 * @company
 * @create 2022-12-02 16:35
 */
@ApiModel(value = "测试外部接口公用dto")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestCommonDto implements Serializable {

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "接口地址")
    private String interfaceUrl;

    @ApiModelProperty(value = "调用类型")
    private String methodType;

    @ApiModelProperty(value = "参数")
    private String params;

}
