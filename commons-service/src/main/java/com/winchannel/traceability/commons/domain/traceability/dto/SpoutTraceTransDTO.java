package com.winchannel.traceability.commons.domain.traceability.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.winchannel.traceability.commons.domain.base.dto.PageInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author dyq
 * @since 2023-02-10
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel(value = "转库pc的dto")
public class SpoutTraceTransDTO extends PageInfo implements Serializable {

    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "二维码")
    private String qrCode;

   /* @ApiModelProperty(value = "sp出库编码，废弃")
    private String sapCustno;

    @ApiModelProperty(value = "sp名称,废弃")
    private String custName;*/

    @ApiModelProperty(value = "转库类型")
    private String transType;

    @ApiModelProperty(value = "sp出库起始时间")
    private String timeStampStart;
    @ApiModelProperty(value = "sp出库结束时间")
    private String timeStampEnd;

    @ApiModelProperty(value = "sku编码")
    private String skuCode;

    @ApiModelProperty(value = "仓库id")
    private Integer customerGpsId;

    @ApiModelProperty(value = "条形码")
    private String beadBarcode;

    @ApiModelProperty(value = "发货单号")
    private String gyDoNumber;

    /**
     * 仓库名称
     */
    @ApiModelProperty(value = "sp转库发货地点")
    private String customerGpsFactoryName;

    /**
     * dot
     */
    @TableField("dot")
    private String sapMaterialNumber;

    @ApiModelProperty(value = "sp出库编码")

    private String createSp;

    @ApiModelProperty(value = "sp名称")
    private String createSpname;


}
