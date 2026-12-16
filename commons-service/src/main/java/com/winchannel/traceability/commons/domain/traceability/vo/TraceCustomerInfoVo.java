package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 *  新注册门店信息Vo
 * </p>
 *
 * @author zwq
 * @since 2023-12-14
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel(value = "新注册门店信息Vo")
public class TraceCustomerInfoVo implements Serializable  {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "门店SAP编码")
    private String custCode;

    @ApiModelProperty(value = "门店外部SAP编码")
    private String extCode;

    @ApiModelProperty(value = "门店类型，REL：门店")
    private String custType;

    @ApiModelProperty(value = "门店名称")
    private String custName;

    @ApiModelProperty(value = "门店地址")
    private String address;

    @ApiModelProperty(value = "门店状态，1：有效")
    private Integer state;

    @ApiModelProperty(value = "上级编码（经销商SAP编码）")
    private String parentCode;

    @ApiModelProperty(value = "仓库编码")
    private String rtmPlant;

    @ApiModelProperty(value = "门店类型（Z00：新注册）")
    private String relType;

    @ApiModelProperty(value = "用户手机号")
    private String mobile;

    @ApiModelProperty(value = "用户编码")
    private String code;

}
