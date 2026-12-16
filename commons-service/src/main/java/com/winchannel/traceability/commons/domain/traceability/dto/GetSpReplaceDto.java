package com.winchannel.traceability.commons.domain.traceability.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-06-02
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_mdm_qr_code")
public class GetSpReplaceDto {
    @Valid
    @ApiModelProperty(value = "二维码/条形码")
    private List<QrCodeDto> list;
}
