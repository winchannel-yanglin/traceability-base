package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LableQrcodeListPageDto extends PageInfo {
    @ApiModelProperty(value = "标签编码")
    private String lableCode;
    @ApiModelProperty(value = "qr编码")
    private String qrCode;
}
