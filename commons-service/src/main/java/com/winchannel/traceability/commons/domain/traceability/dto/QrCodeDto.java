package com.winchannel.traceability.commons.domain.traceability.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.constant.Constant;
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
@TableName("trace_mdm_qr_code")
public class QrCodeDto {
    @NotBlank(message = Constant.MESSAGE.CODE_2044)
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @NotBlank(message = Constant.MESSAGE.CODE_2029)
    @ApiModelProperty(value = "条形码")
    private String barCode;
}
