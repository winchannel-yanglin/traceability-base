package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zwq
 * @Description
 * @Date 2022/5/24
 **/
@Data
public class AfterSaleDeleteDto extends BasePageRequest {

    @ApiModelProperty(value = "主键ID")
    private Integer transId;

}
