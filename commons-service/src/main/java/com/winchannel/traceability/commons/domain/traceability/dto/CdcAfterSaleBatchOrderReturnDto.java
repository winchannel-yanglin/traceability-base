package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 售后订单仓库批量退货DTO
 */
@Data
public class CdcAfterSaleBatchOrderReturnDto {

    @NotNull(message = Constant.MESSAGE.CODE_2045)
    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;

    @Valid
    @ApiModelProperty(value = "订单条码等信息")
    private List<AfterSalerQrCodeDto> list;

}
