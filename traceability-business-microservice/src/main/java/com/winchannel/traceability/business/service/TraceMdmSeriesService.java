package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceMdmSeriesListPage;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmSeries;
import com.winchannel.traceability.commons.domain.upload.dto.TraceMdmProductImportDto;
import com.winchannel.traceability.commons.domain.upload.dto.TraceMdmSeriesImportDto;
import com.winchannel.traceability.commons.response.ResponseResult;

import java.util.List;


/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/2017:33
 */
public interface TraceMdmSeriesService extends IService<TraceMdmSeries> {


    String getForwardUrl(String q) ;

    ResponseResult traceMdmSeriesListPage(TraceMdmSeriesListPage traceMdmSeriesListPage);

    ResponseResult saveTraceMdmProduct(TraceMdmSeries traceMdmSeries);

    ResponseResult uploadTraceMdmSeries(List<TraceMdmSeriesImportDto> list);
}
