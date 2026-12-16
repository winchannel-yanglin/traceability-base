package com.winchannel.traceability.commons.domain.traceability.dto;

import lombok.Data;
import com.winchannel.traceability.commons.domain.base.dto.PageInfo;

@Data
public class TraceMdmQrCodeHashListPageDto extends PageInfo {
    private String qrCode;
}
