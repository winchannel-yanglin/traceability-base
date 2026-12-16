package com.winchannel.traceability.commons.domain.traceability.model;

import com.winchannel.traceability.commons.domain.base.model.Base;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
@Data
public class TraceProdMaterialOevsrp extends Base implements Serializable {

    private String bt;

    private String dpic;

    private String sapOeCode;

    private String rpCode;
}