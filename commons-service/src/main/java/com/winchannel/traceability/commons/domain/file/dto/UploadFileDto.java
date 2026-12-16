package com.winchannel.traceability.commons.domain.file.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.File;
import java.io.InputStream;
import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/59:48
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadFileDto implements Serializable {

    @ApiModelProperty(value = "文件存放路径+文件名")
    String filePath;

    @ApiModelProperty(value = "文件流")
    InputStream inputStream;


}
