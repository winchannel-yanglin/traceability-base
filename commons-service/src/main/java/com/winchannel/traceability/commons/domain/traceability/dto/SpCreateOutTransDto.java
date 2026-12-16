package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-27
 */
@Data
public class SpCreateOutTransDto {

    @Valid
    @ApiModelProperty(value = "二维码")
    private List<String> list;
    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;
    @ApiModelProperty(value = "订单编号")
    private String orderNo;;
    @ApiModelProperty(value = "完成标识 默认1 完成2")
    private String completeFlag = "1";
}
