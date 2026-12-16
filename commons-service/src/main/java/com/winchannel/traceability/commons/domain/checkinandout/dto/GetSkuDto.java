package com.winchannel.traceability.commons.domain.checkinandout.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-06-9
 */
@Data
public class GetSkuDto {
    @NotBlank(message = Constant.MESSAGE.CODE_2029)
    @ApiModelProperty(value = "条形码")
    private String barCode;
}
