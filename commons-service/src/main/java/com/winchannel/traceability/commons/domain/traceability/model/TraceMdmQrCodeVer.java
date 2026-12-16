package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName("trace_mdm_qr_code_ver")
public class TraceMdmQrCodeVer implements Serializable {

    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "verId")
    @TableId(value = "ver_id", type = IdType.AUTO)
    private Integer verId;
    @ApiModelProperty(value = "版本")
    @TableField("version")
    private String version;
    @ApiModelProperty(value = "固特异编码")
    @TableField("gycode")
    private String gycode;
    @ApiModelProperty(value = "销售国")
    @TableField("sale_country")
    private String saleCountry;
    @ApiModelProperty(value = "有效期开始")
    @TableField("valid_from")
    private String validFrom;
    @ApiModelProperty(value = "有效期结束")
    @TableField("valid_to")
    private String validTo;
    @ApiModelProperty(value = "创建时间")
    @TableField("created")
    private Date created;
    @ApiModelProperty(value = "创建人")
    @TableField("created_by")
    private String createdBy;
    @ApiModelProperty(value = "修改时间")
    @TableField("updated")
    private Date updated;
    @ApiModelProperty(value = "修改人")
    @TableField("updated_by")
    private String updatedBy;


}
