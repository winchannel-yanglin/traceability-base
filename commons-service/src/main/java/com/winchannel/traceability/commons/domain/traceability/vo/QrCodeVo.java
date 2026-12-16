package com.winchannel.traceability.commons.domain.traceability.vo;

import com.baomidou.mybatisplus.annotation.TableName;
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
 * @since 2021-06-18
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_mdm_qr_code")
public class QrCodeVo {
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "条形码")
    private String barCode;
}
