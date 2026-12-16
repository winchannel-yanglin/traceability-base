package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.constant.Constant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**

 *
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel(value = "服务商、仓库缓存DTO")
public class ScanQrCodeCacheDto implements Serializable {

    @ApiModelProperty(value = "缓存类型：1：仓库；2：服务商;3：转库")
    @NotNull(message = "缓存类型不能为空")
    private Integer cacheType;

    @ApiModelProperty(value = "SAP发货单（仓库类型时必须传）")
    private String dnCode;

    @ApiModelProperty(value = "订单号（服务商时必传）")
    private String orderNo;

    @NotBlank(message = Constant.MESSAGE.CODE_2044)
    @ApiModelProperty(value = "二维码")
    private String qrCode;

    @NotBlank(message = Constant.MESSAGE.CODE_2029)
    @ApiModelProperty(value = "条形码")
    private String barCode;

    @ApiModelProperty(value = "skuCode")
    private String skuCode;

    @ApiModelProperty(value = "skuCodeList")
    private List<String> skuCodeList;

    @ApiModelProperty(value = "经度")
    private String gpsLon;

    @ApiModelProperty(value = "维度")
    private String gpsLat;

   /* @NotBlank(message = Constant.MESSAGE.CODE_2029)
    @ApiModelProperty(value = "in(入库)/out（出库）/spout（转库）出入标识(默认out)暂时不要" ,hidden = true)
    private String transType = Constant.TRANSTYPE.OUT;*/
}
