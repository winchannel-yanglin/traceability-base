package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class TraceProdMaterialListPageDto implements Serializable {

    private Integer pageNum;
    private Integer pageSize;
    private String query;

    @ApiModelProperty(value = "轮胎条形码")
    private String brCode;

    @ApiModelProperty(value = "物料编码")
    private String materialNo;
}
