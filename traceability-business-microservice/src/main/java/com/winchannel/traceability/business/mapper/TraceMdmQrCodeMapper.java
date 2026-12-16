package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCode;
import com.winchannel.traceability.commons.domain.traceability.vo.AfterSaleReturnOrderVo;
import com.winchannel.traceability.commons.domain.traceability.vo.CdcDataStatisticsVo;
import com.winchannel.traceability.commons.domain.traceability.vo.DataStatisticsVo;
import com.winchannel.traceability.commons.domain.traceability.vo.GetDnCodeVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
@Mapper
public interface TraceMdmQrCodeMapper extends BaseMapper<TraceMdmQrCode> {

    int insertBatch(@Param("list") List<TraceMdmQrCode> traceTransList);

    List<DataStatisticsVo> getDataStatistics(@Param("statistics") DataStatisticsDto dataStatisticsDto,@Param("offset")Integer offset,@Param("size")Integer size,@Param("spCodeList") String spCodeList);

    List<DataStatisticsVo> getDataStatisticsAll(@Param("statistics") DataStatisticsDto dataStatisticsDto,@Param("offset")Integer offset,@Param("size")Integer size,@Param("spCodeList") String spCodeList);

    List<DataStatisticsVo> getDataStatistics();

    List<DataStatisticsVo> getDataStatisticsByTime();

    Integer  getDataStatisticsCount(@Param("statistics") DataStatisticsDto dataStatisticsDto,@Param("spCodeList") String spCodeList);

    /**
     * 售后订单退货统计列表数量查询
     * @param afterSaleReturnOrderDto
     * @return
     */
    Integer  queryAfterSaleReturnOrderCount(@Param("afterSale") AfterSaleReturnOrderDto afterSaleReturnOrderDto);

    /**
     * 售后订单退货统计列表查询
     * @param afterSaleReturnOrderDto
     * @return
     */
    List<AfterSaleReturnOrderVo> queryAfterSaleReturnOrder(@Param("afterSale") AfterSaleReturnOrderDto afterSaleReturnOrderDto, @Param("offset")Integer offset, @Param("size")Integer size);

    Integer  getDataStatisticsCountAll(@Param("statistics") DataStatisticsDto dataStatisticsDto,@Param("spCodeList") String spCodeList);

    List<GetDnCodeVo> getDnCodeList(@Param("getDnCodeListDto") GetDnCodeListDto getDnCodeListDto,@Param("spCode")String spCode,@Param("source") String source);

    List<TraceMdmQrCode> getQrCodeListByQrCodeOrBrCode(@Param("qrcodeList") List<String> qrcodeList,@Param("barcodeList") List<String> barcodeList);

    List<TraceMdmQrCode> alertQueryTraceMdmQrCodeLable();

    List<TraceMdmQrCode> alertQueryTraceMdmQrCodeBarCode();

    List<TraceMdmQrCode> alertQueryTraceMdmQrCodeQrCode();

    List<CdcDataStatisticsVo> getCdcDataStatistics(@Param("statistics") CdcDataStatisticsDto cdcdataStatisticsDto, @Param("offset")Integer offset, @Param("size")Integer size, @Param("spCodeList") String spCodeList, @Param("userType") String userType);

    Integer  getCdcDataStatisticsCount(@Param("statistics") CdcDataStatisticsDto cdcdataStatisticsDto,@Param("spCodeList") String spCodeList,@Param("userType") String userType);

    List<TraceMdmQrCode> getQrCodeListByQrCode(@Param("qrcodeList") List<String> qrcodeList);

    List<TraceMdmQrCode> getQrCodeListByBrCode(@Param("barcodeList") List<String> barcodeList);

    /**
     * 拉取第三方售后退货订单
     * @param pullAfterSaleReturnOrderDto
     * @return
     */
    List<AfterSaleReturnOrderVo> pullAfterSaleReturnOrder(@Param("afterSale") PullAfterSaleReturnOrderDto pullAfterSaleReturnOrderDto);


}
