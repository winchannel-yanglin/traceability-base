package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.commons.domain.traceability.dto.DataStatisticsDto;
import com.winchannel.traceability.commons.domain.traceability.model.TransDataStatistics;
import com.winchannel.traceability.commons.domain.traceability.vo.DataStatisticsVo;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * @Auther: 你的名字
 * @Date: 2021/11/05/16:21
 * @Description:
 */
public interface TransDataStatisticsService extends IService<TransDataStatistics> {
    void insertData();

    void insertByTime();

    ResponseResult getDataStatistics(DataStatisticsDto dataStatisticsDto, String pageType) throws JsonProcessingException;

}
