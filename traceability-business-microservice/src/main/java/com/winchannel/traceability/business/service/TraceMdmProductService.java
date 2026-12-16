package com.winchannel.traceability.business.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceMdmProductListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmProduct;
import com.winchannel.traceability.commons.domain.upload.dto.TraceMdmProductImportDto;
import com.winchannel.traceability.commons.response.ResponseResult;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
public interface TraceMdmProductService extends IService<TraceMdmProduct> {
        void updateSkuName();

    ResponseResult traceMdmProductListPage(TraceMdmProductListPageDto traceMdmProductListPageDto);

    ResponseResult saveTraceMdmProduct(TraceMdmProduct traceMdmProduct);

    ResponseResult uploadTraceMdmProduct(List<TraceMdmProductImportDto> list);

    List<String> getAllSapCode();

    boolean existSapCode(String sapCode);
}
