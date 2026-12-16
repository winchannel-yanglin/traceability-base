package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class SelectCustomerGpsListDto implements Serializable {
    @ApiModelProperty("当前页数")
    protected Integer pageNum;

    @ApiModelProperty("分页大小")
    protected Integer pageSize;

    @ApiModelProperty(value = "仓库名称")
    private String factoryName;

    @ApiModelProperty(value = "sp/门店名称")
    private String custName;

    @ApiModelProperty(value = "sp/门店类型")
    private String custType;

    @ApiModelProperty(value = "地址")
    private String address;
}
