package com.winchannel.traceability.commons.domain.base.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 分页vo
 * @date 2021/4/2715:22
 */
@Data
public class PageInfo implements Serializable {

    private Integer pageNum;
    private Integer pageSize;
    private String query;
}
