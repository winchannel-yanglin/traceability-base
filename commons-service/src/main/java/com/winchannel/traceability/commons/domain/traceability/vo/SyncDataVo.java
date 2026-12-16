package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.File;

/**
 * @Auther: 你的名字
 * @Date: 2021/06/02/13:50
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SyncDataVo implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("xml文件")
    private File xmlFile;

    @ApiModelProperty("传输类型")
    private String entityType;
}
