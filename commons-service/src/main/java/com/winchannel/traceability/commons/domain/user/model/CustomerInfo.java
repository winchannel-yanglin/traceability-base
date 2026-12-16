package com.winchannel.traceability.commons.domain.user.model;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 
 * </p>
 *
 * @author liuhaowen
 * @since 2021-05-12
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("base_customer_info")
public class CustomerInfo extends Base implements Serializable {


    @ApiModelProperty(value = "sp/门店编码")
    private String custCode;

    @ApiModelProperty(value = "sp/门店外部编码")
    private String extCode;

    @ApiModelProperty(value = "sp/门店类型")
    private String custType;

    @ApiModelProperty(value = "sp/门店名称")
    private String custName;

    @ApiModelProperty(value = "sp/门店状态")
    private Integer state;

    @ApiModelProperty(value = "仓库信息")
    @TableField(exist = false)
    private List<CustomerGps> factoryData;

    @ApiModelProperty(value = "上级编码")
    private String parentCode;


    @ApiModelProperty(value = "SP和 SHIPTOcode关系")
    private String rtmPlant;

    @ApiModelProperty(value = "门店类型")
    private String relType;

}
