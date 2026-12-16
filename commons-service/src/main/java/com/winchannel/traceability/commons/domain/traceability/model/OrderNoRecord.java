package com.winchannel.traceability.commons.domain.traceability.model;


import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "order_no_record", description = "")
public class OrderNoRecord extends Base implements Serializable {

    private String orderNo;

    private String orderStatus;
}