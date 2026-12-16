package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.traceability.vo.TraceCustomerInfoVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TraceCustomerInfoDto {

    @ApiModelProperty(value = "1:B2B")
    private Integer flag;

    @ApiModelProperty(value = "新注册门店信息")
    private List<TraceCustomerInfoVo> rtmOrderMasterDataList;


}
