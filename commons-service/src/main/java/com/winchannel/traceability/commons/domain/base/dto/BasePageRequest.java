package com.winchannel.traceability.commons.domain.base.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 *
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-20
 */
@Data
public class BasePageRequest implements Serializable {

    @ApiModelProperty("当前页数")
    protected Integer pageNum;

    @ApiModelProperty("分页大小")
    protected Integer pageSize;

    private String query;

    public Integer getPageNum() {
        if (this.pageNum == null || this.pageNum < 1) {
            this.pageNum = 1;
        }
        return this.pageNum;
    }

    public Integer getPageSize() {
        if (this.pageSize == null || this.pageSize < 1) {
            this.pageSize = 20;
        }
        return this.pageSize;
    }
}
