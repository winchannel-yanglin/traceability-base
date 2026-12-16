package com.winchannel.traceability.commons.domain.traceability.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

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
public class GetBindingQrCodeDto {
    @ApiModelProperty(value = "SAP发货单")
    private String dnCode;
    @ApiModelProperty(value = "服务商编码")
    private String spCode;
    @ApiModelProperty(value = "服务商名称")
    private String spName;
    @NotNull(message = Constant.MESSAGE.CODE_2045)
    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;
    @Valid
    @ApiModelProperty(value = "二维码/条形码")
    private List<QrCodeDto> list;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "门店编码")
    private String relCode;

}
