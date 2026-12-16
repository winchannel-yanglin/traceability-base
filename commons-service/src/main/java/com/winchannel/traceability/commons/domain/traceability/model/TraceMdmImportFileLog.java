package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * dyq
 * </p>
 *
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_mdm_import_file_log")
public class TraceMdmImportFileLog  implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value="id",type= IdType.AUTO)
    private Integer id;



    @ApiModelProperty(value = "文件类型：1二维码；2条形码；3oe与rp关系")
    @TableField("file_type")
    private String fileType;
    @ApiModelProperty(value = "文件原始名称")
    @TableField("file_orginal_name")
    private String fileOrginalName;
    @ApiModelProperty(value = "服务器保存的文件名称")
    @TableField("file_server_name")
    private String fileServerName;
    @ApiModelProperty(value = "导入文件中的数据个数")
    @TableField("file_data_num")
    private Integer fileDataNum;
    @ApiModelProperty(value = "导入时间")
    @TableField("file_import_time")
    private Date fileImportTime;
    @ApiModelProperty(value = "导入数据的状态1：成功；2：失败")
    @TableField("file_import_status")
    private String fileImportStatus;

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
