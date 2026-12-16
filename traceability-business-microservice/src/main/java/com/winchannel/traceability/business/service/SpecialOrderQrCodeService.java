package com.winchannel.traceability.business.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.commons.domain.traceability.dto.GetBindingQrCodeDto;
import com.winchannel.traceability.commons.domain.traceability.dto.GetDnCodeListDto;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectRtmOrderMasterDataList;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectWaitingCancelRtmOrderRequestDTO;
import com.winchannel.traceability.commons.response.ResponseResult;

public interface SpecialOrderQrCodeService {
    ResponseResult getSpecialOrderDnCodeList(GetDnCodeListDto getDnCodeListDto) throws Exception;
    ResponseResult getSpecialOrderDnCodeListNew(GetDnCodeListDto getDnCodeListDto) throws Exception;

    ResponseResult checkDnCode(String dnCode);

    ResponseResult getSpecialOrderCdcBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException;
    ResponseResult getSpecialOrderCdcBindingTransNew(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException;

    ResponseResult selectRtmOrderMasterDataList(SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) throws JsonProcessingException;

    ResponseResult selectRtmOrderMasterDataOne(SelectRtmOrderMasterDataList selectRtmOrderMasterDataList);

    void downloadRtmOrderMasterData(SelectRtmOrderMasterDataList selectRtmOrderMasterDataList) throws JsonProcessingException;

    ResponseResult updateRtmOrderMasterData(SelectRtmOrderMasterDataList selectRtmOrderMasterDataList);

    ResponseResult selectWaitingCancelRtmOrderMasterDataList(SelectWaitingCancelRtmOrderRequestDTO selectWaitingCancelRtmOrderRequestDTO);

    void downloadLongTailDataStatistics(SelectWaitingCancelRtmOrderRequestDTO selectWaitingCancelRtmOrderRequestDTO);
}
