package com.winchannel.traceability.commons.domain.traceability.vo;

import com.winchannel.traceability.commons.domain.checkinandout.vo.CheckInAndOutVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.Valid;
import java.util.List;

@Data
public class GetSapDnCodeListVo implements java.io.Serializable {
    @ApiModelProperty(value = "产品名称")
    private String skuName;
    @ApiModelProperty(value = "sku数量")
    private String skuNum;
    @ApiModelProperty(value = "skuCode")
    private String skuCode;
    @ApiModelProperty(value = "当前sku数量")
    private String skuNums;
    @ApiModelProperty(value = "顺序")
    private Integer order;
    @Valid
    @ApiModelProperty(value = "二维码/条形码")
    private List<QrCodeVo> list;
    @ApiModelProperty(value = "缓存中的二维码/条形码")
    private List<CheckInAndOutVo> cacheList;
}
