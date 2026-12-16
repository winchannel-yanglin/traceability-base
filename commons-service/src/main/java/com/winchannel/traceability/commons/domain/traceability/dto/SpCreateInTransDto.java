package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-27
 */
@Data
public class SpCreateInTransDto {
    @NotBlank(message = Constant.MESSAGE.CODE_2046)
    @ApiModelProperty(value = "SAP发货单")
    private String dnCode;
    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;
    @ApiModelProperty(value = "推送sap开关默认开启 1开启  2关闭")
    private String sapFlag ="1";

}
