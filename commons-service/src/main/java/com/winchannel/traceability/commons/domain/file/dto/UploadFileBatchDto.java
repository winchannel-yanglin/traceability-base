package com.winchannel.traceability.commons.domain.file.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/817:17
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadFileBatchDto implements Serializable {

    @ApiModelProperty(value = "文件路径")
    String folderPath;

    @ApiModelProperty(value = "后缀名")
    String suffix;

    @ApiModelProperty(value = "是否删除")
    boolean isDeleted;
}
