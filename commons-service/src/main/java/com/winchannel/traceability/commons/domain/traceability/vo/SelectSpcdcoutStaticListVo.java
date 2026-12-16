package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "多仓出库返回vo")
public class SelectSpcdcoutStaticListVo  implements Serializable {

    @ApiModelProperty(value = "sapCode")
    private String sapCustno;
    @ApiModelProperty(value = "服务商名称")
    private String custName;
    @ApiModelProperty(value = "出库时间")
    private String timeStamp;
    @ApiModelProperty(value = "订单编号")
    private String orderNo;
    @ApiModelProperty(value = "产品编码")
    private String skuCode;
    @ApiModelProperty(value = "产品个数")
    private String skuCount;
    @ApiModelProperty(value = "服务商仓库名称")
    private String customerGpsFactoryName;
    /*@ApiModelProperty(value = "创建时间")
    private Date createdTime;*/
    /*@ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;*/

}
