package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: SP发货SP确认
 * @date 2021/11/2415:44
 */
@Data
public class SpConfirmToSpDto {

    @ApiModelProperty(value = "二维码")
    private List<String> qrCodeList;

    @ApiModelProperty(value = "要发给的服务商Code")
    private String spCode;

    @ApiModelProperty(value = "要发给的服务商Name")
    private String spName;

    @ApiModelProperty(value = "要发给的服务商类型")
    private String spType;

    @ApiModelProperty(value = "SAP发货单号")
    private String dnCode;

    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;
}
