package com.winchannel.traceability.commons.domain.checkinandout.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.List;

@Data
public class CheckInAndOutAppDto {
    @ApiModelProperty(value = "二维码")
    private List<String> qrCode;
    @ApiModelProperty(value = "条形码")
    private String barCode;
}
