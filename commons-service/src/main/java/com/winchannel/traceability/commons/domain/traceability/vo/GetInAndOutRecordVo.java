package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetInAndOutRecordVo {

    @ApiModelProperty(value = "货单")
    private String  dnCode;

    @ApiModelProperty(value = "skuCode")
    private String skuCode;

    @ApiModelProperty(value = "产品名称")
    private String prodName;

    @ApiModelProperty(value = "数量")
    private String num;

    @ApiModelProperty(value = "时间")
    private String times;

    @ApiModelProperty(value = "条形码")
    private String brCode;

}
