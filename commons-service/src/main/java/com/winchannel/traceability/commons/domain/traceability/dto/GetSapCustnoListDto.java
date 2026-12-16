package com.winchannel.traceability.commons.domain.traceability.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-18
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_trans")
public class GetSapCustnoListDto extends BasePageRequest {
    @ApiModelProperty(value = "in/out出入标识")
    private String transType;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

}
