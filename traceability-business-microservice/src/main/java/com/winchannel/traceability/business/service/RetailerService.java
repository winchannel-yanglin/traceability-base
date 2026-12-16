package com.winchannel.traceability.business.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.commons.domain.traceability.dto.RetailerDto;
import com.winchannel.traceability.commons.domain.traceability.dto.ScanDataDto;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 门店收货出货接口
 * @date 2021/6/710:35
 */
public interface RetailerService {

    ResponseResult retaliterReceiptAndShipp(RetailerDto retailerDto) throws JsonProcessingException;
    ResponseResult queryOrderScanData(ScanDataDto scanDataDto);
    ResponseResult checkQrCodeAndRetSkuData(RetailerDto retailerDto);

    ResponseResult retaliterReceipt(RetailerDto retailerDto);

    ResponseResult deliveryReceipt(RetailerDto retailerDto) throws JsonProcessingException;
}
