package com.winchannel.traceability.commons.domain.traceability.model;

import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "base_call_record", description = "")
public class BaseCallRecord extends Base implements Serializable {

    private String url;

    private String requestBody;

    private String responseBody;

    private String gyDoNumber;

    private String completeFlag;

    private String groupingQrCode;

}