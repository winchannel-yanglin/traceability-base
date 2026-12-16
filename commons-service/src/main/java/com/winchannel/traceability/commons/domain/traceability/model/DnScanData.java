package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author dyq
 * @since 2023-02-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class DnScanData  implements Serializable  {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    /*@TableId(value = "id", type = IdType.AUTO)
    private Integer id;*/

    /**
     * 发货单
     */
    @TableField("gy_do_number")
    private String gyDoNumber;

    /**
     * 发货单下的总数量
     */
    @TableField("num")
    private Integer num;

    /**
     * 采集数量
     */
    @TableField("scan_num")
    private Integer scanNum;

    /**
     * 仓库名称
     */
    @TableField("factory_Name")
    private String factoryName;

    /**
     * 服务商、仓库编码
     */
    @TableField("sp_code")
    private String spCode;

    /**
     * 仓库id
     */
    @TableField("gps_id")
    private Integer gpsId;

    /**
     * 状态：1：已采集完,并已提交；2：未采集完
     */
    @TableField("status")
    private String status;

    @TableId(value="id",type= IdType.AUTO)
    private Integer id;

    @TableField(fill = FieldFill.INSERT)
    private Date createdTime;

    @TableField(fill = FieldFill.UPDATE)
    private Date updatedTime;

    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(fill = FieldFill.UPDATE)
    private String updatedBy;

    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer isDeleted;


}
