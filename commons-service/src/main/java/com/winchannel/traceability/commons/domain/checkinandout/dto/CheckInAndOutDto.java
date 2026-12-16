package com.winchannel.traceability.commons.domain.checkinandout.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-14
 */
@Data
public class CheckInAndOutDto extends ReturnLogDto  implements Serializable {
    //@NotBlank(message = Constant.MESSAGE.CODE_2044)
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "条形码")
    private String barCode;
    @ApiModelProperty(value = "退单调用标识")
    private String spShip;

    // --------------------------出库或者转库时参数入参 start-----------------------------
    @ApiModelProperty(value = "SAP发货单 仓库校验出库校验成功后或sp转库校验成功后保存缓存时使用")
    private String dnCode;
    @ApiModelProperty(value = "订单号 经销商出库校验成功后保存缓存时使用")
    private String orderNo;
    @ApiModelProperty(value = "1：经销商出库，2：经销商转库")
    private String spCacheType;

    @ApiModelProperty(value = "skuCodeList")
    private List<String> skuCodeList;

    @ApiModelProperty(value = "经度")
    private String gpsLon;

    @ApiModelProperty(value = "维度")
    private String gpsLat;

    // --------------------------出库或者转库时参数入参 end-----------------------------
}
