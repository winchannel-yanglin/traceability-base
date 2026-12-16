package com.winchannel.traceability.commons.domain.user.vo;

import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/6/315:30
 */
@Data
public class UserUtilVo implements Serializable {
    @ApiModelProperty(value = "用户")
    private User user;

    @ApiModelProperty(value = "服务商或仓库信息")
    private CustomerInfo customerInfo;

    @ApiModelProperty(value = "token")
    private String token;

    @ApiModelProperty(value = "用户数据权限集合")
    private List<String> userDataPermission;
}
