package com.winchannel.traceability.commons.domain.traceability.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetInAndOutRecordBean {
    private String sapCustno;
    private String custType;
    private String transType;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

}
