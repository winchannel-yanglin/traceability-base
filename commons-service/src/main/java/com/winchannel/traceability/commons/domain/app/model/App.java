package com.winchannel.traceability.commons.domain.app.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("base_app")
public class App extends Base implements Serializable {
    @ApiModelProperty(value = "当前版本")
    private String lastVersion;

    @ApiModelProperty(value = "下载地址")
    private String softwarePath;

    @ApiModelProperty(value = "包分类")
    private String grp;

    @ApiModelProperty(value = "平台")
    private String platform;

    @ApiModelProperty(value = "升级内容")
    private String tips;

    @ApiModelProperty(value = "发布 1是 2否")
    private String release;

    @ApiModelProperty(value = "强制升级  1是 2否")
    private String force;

    @ApiModelProperty(value = "创建版本")
    private String createdVersion;
}
