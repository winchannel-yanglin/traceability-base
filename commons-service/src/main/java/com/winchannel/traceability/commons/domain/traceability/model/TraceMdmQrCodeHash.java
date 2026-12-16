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
@TableName("trace_mdm_qr_code_hash")
public class TraceMdmQrCodeHash implements Serializable {

    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "hashId")
    @TableId(value = "hash_id", type = IdType.AUTO)
    private Integer hashId;
    @ApiModelProperty(value = "版本")
    @TableField("version")
    private String version;
    @ApiModelProperty(value = "销售国")
    @TableField("sale_country")
    private String saleCountry;
    @ApiModelProperty(value = "二维码")
    @TableField("qr_code")
    private String qrCode;
    @ApiModelProperty(value = "hash码")
    @TableField("hash")
    private String hash;
    @ApiModelProperty(value = "创建时间")
    @TableField("create_date")
    private String createDate;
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
    @ApiModelProperty(value = "skuCode")
    @TableField("sku_code")
    private String skuCode;

}
