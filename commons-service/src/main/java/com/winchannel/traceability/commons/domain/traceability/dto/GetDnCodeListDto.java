package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class GetDnCodeListDto extends BasePageRequest {
    @NotBlank(message = Constant.MESSAGE.CODE_2046)
    @ApiModelProperty(value = "SAP发货单")
    private String dnCode;
}
