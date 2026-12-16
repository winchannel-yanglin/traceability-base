package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 *  返回前端页面展示
 * </p>
 *
 * @author dyq
 * @since 2023-02-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel(value = "未扫码的展示字段")
public class DnScanDataVO  implements Serializable  {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Integer id;

    /**
     * 发货单
     */
    @ApiModelProperty(value = "发货单")
    private String gyDoNumber;

    /**
     * 发货单下的总数量
     */
    @ApiModelProperty(value = "发货单下的总数量")
    private Integer num;

    /**
     * 采集数量
     */
    @ApiModelProperty(value = "采集数量")
    private Integer scanNum;

    /**
     * 仓库名称
     */
    @ApiModelProperty(value = "仓库名称")
    private String factoryName;

    /**
     * 服务商、仓库编码
     */
    @ApiModelProperty(value = "服务商、仓库编码")
    private String spCode;

    /**
     * 仓库id
     */
    @ApiModelProperty(value = "仓库id")
    private Integer gpsId;

    /**
     * 状态：1：已采集完；2：未采集完
     */
    @ApiModelProperty(value = "状态：1：已采集完；2：未采集完")
    private String status;


}
