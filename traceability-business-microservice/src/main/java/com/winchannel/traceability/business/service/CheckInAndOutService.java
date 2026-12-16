package com.winchannel.traceability.business.service;

import com.winchannel.traceability.commons.domain.checkinandout.dto.CheckInAndOutDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSkuDto;
import com.winchannel.traceability.commons.domain.traceability.dto.GetHashDto;
import com.winchannel.traceability.commons.response.ResponseResult;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Traceability轮胎出入库统一校验逻辑
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-14
 */
public interface CheckInAndOutService {
    /**
     *  二维码/条形码校验
     * @param checkInAndOut 二维码/条形码集合
     * @param barCodeType  是否校验条形码标识
     * @param completeFlag 是否校验completeFlag标识
     * @return
     */
    ResponseResult getCheckInAndOut(CheckInAndOutDto checkInAndOut,Integer barCodeType,String completeFlag,String userType);

    ResponseResult getCheckInAndOutForCDC(CheckInAndOutDto checkInAndOut,Integer barCodeType,String completeFlag,String userType, String custType);
    /**
     *@description  经销商出库新校验 （2022.8.30）
     *@params
     *@return  
     *@author dyq
     *@date  2022/8/31
     */
    ResponseResult getCheckInAndOutNew(CheckInAndOutDto checkInAndOut,Integer barCodeType,String completeFlag,String userType);

    /**
     *  根据条形码返回sku
     * @param getSkuDto
     * @return
     * @throws Exception
     */
    ResponseResult getSku(GetSkuDto getSkuDto);

    /**
     * @param map          key是qrCode  value是brCode
     * @param barCodeType  是否校验条形码标识
     * @param completeFlag 是否校验completeFlag标识
     * @return
     */
    ResponseResult getCheckInAndOutByList(Map<String, String> map, Integer barCodeType, String completeFlag,String userType);
    /**
     *@description 
     *@params   sp 校验工具 仅校验qrcode,barcode 是否在qrcode 中是否存在
     *@return  
     *@author dyq
     *@date  2022/8/29
     */
    ResponseResult getCheckInAndOutByListBySp(Map<String, String> map, Integer barCodeType, String completeFlag,String userType);

    /**
     * 对比hash值
     * @param getHashDto
     * @return
     */
     ResponseResult getHash(List<GetHashDto> getHashDto);

}
