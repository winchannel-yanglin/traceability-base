package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetSelectTraceMdmOperationRecordDto extends BasePageRequest {
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "未完成扫码")
    private String scanCodeFlag;
    @ApiModelProperty(value = "是否成功")
    private String successFlag;

}
