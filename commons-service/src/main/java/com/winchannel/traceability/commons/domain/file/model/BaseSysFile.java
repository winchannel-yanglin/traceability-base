package com.winchannel.traceability.commons.domain.file.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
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
 * @date 2021/7/515:15
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("base_file")
public class BaseSysFile extends Base implements Serializable {

    @ApiModelProperty(value = "文件编码")
    private String code;

    @ApiModelProperty(value = "文件路径")
    private String filePath;

    @ApiModelProperty(value = "文件名称")
    private String fileName;

    @ApiModelProperty(value = "操作")
    private String operate;
}
