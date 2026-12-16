package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_mdm_product")
public class TraceMdmProduct implements Serializable {

    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "产品Id")
    @TableId(value = "prod_id", type = IdType.AUTO)
    private Integer prodId;
    @ApiModelProperty(value = "产品编码")
    @TableField("prod_code")
    private String prodCode;
    @ApiModelProperty(value = "EXT编码")
    @TableField("ext_code")
    private String extCode;
    @ApiModelProperty(value = "产品名城")
    @TableField("prod_name")
    private String prodName;
    @ApiModelProperty(value = "状态")
    @TableField("state")
    private Integer state;
    @ApiModelProperty(value = "创建时间")
    @TableField("created_time")
    private Date createdTime;
    @ApiModelProperty(value = "创建人")
    @TableField("created_by")
    private String createdBy;
    @ApiModelProperty(value = "修改时间")
    @TableField("updated_time")
    private Date updatedTime;
    @ApiModelProperty(value = "修改人")
    @TableField("updated_by")
    private String updatedBy;

    @ApiModelProperty(value = "产品花纹")
    @TableField("prod_series")
    private String prodSeries;
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer isDeleted;

    @Version
    @TableField(fill = FieldFill.INSERT)
    private Integer version;
}
