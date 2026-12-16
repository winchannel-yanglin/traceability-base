package com.winchannel.traceability.commons.domain.user.dto;

import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author lijiasen
 * @since 2021-05-14
 */
@Data
public class CustomerInfoDto extends BasePageRequest {

    @ApiModelProperty(value = "sp/门店类型")
    private String custType;

}
