package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import lombok.Data;

@Data
public class TraceProdMaterialOeVsRpListPage extends PageInfo {

    private String sapOeCode;

    private String rpCode;
}
