package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class GetSpCancellationOfOrderSingleDto {
    @NotNull(message = Constant.MESSAGE.CODE_2045)
    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;
    @Valid
    @ApiModelProperty(value = "二维码/条形码")
    private List<QrCodeDto> list;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "订单下的轮胎总数")
    private Integer skucodeSum;
}
