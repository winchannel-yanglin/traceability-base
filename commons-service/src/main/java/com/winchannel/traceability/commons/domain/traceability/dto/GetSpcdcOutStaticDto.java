package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class GetSpcdcOutStaticDto extends PageInfo implements Serializable {
    @NotNull(message = Constant.MESSAGE.CODE_2045)
    @ApiModelProperty(value = "服务商sapcode")
    private String sapCustno;
    @ApiModelProperty(value = "服务商名称")
    private String custName;
    @ApiModelProperty(value = "rtm订单号")
    private String orderNo;
    @ApiModelProperty(value = "sp仓库仓库名称")
    private String customerGpsFactoryName;
    @ApiModelProperty(value = "sp出库起始时间")
    private String spOutTimeStart;
    @ApiModelProperty(value = "sp出库结束时间")
    private String spOutTimeEnd;
}
