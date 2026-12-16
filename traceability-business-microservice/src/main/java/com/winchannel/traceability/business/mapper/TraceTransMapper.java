package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.winchannel.traceability.commons.domain.traceability.dto.DataStatisticsDto;
import com.winchannel.traceability.commons.domain.traceability.dto.GetSpcdcOutStaticDto;
import com.winchannel.traceability.commons.domain.traceability.model.GetInAndOutRecordBean;
import com.winchannel.traceability.commons.domain.traceability.model.TraceSpTransferRecord;
import com.winchannel.traceability.commons.domain.traceability.model.TraceTrans;
import com.winchannel.traceability.commons.domain.traceability.vo.*;
import org.apache.ibatis.annotations.Delete;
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
public interface TraceTransMapper extends BaseMapper<TraceTrans> {

    int insertBatch(@Param("list") List<TraceTrans> traceTrans);

    List<TraceTrans> selectTraceByCreated();

	List<TraceTrans> queryOrderScanData(@Param("orderNo") String orderNo);

	List<TraceTrans> queryOrderScanDataByType(@Param("orderNo") String orderNo,@Param("transType") String transType);

	List<ScanDataVo> getListByDnCode(@Param("dnCode") String dnCode,@Param("custType") String custType,@Param("transType") String transType);

	List<GetInAndOutRecordVo> getInAndOutRecordList(@Param("getInAndOutRecordBean") GetInAndOutRecordBean getInAndOutRecordBean);

	List<TraceTrans> selectTraceByLinkType();

	List<ScanDataVo> queryOrderScanDataByTypes(@Param("orderNo") String orderNo,@Param("transType") String transType,@Param("custType") String custType);

	List<TraceTrans> selectTraceByQrcode(@Param("qrcodeList") List<String> qrcodeList);


	List<TraceTrans> selectListByQrCode(@Param("qrCode")String qrCode,@Param("custType")String custType,@Param("transType") String transType);

	int customUpdateById(@Param("trans")TraceTrans trans);

	int insertOne(@Param("item") TraceTrans traceTrans);

	List<TraceTransVo> selectListByBarCode(@Param("barCode")String barCode);

	List<TraceTransVo> getTraceTransByStatistics(@Param("statistics")DataStatisticsDto dataStatisticsDto,@Param("spCodeList") String spCodeList);

	List<TransVo> getAllTransVo(@Param("list") List<String> list,@Param("orderCategory")String orderCategory);

    List<TraceSpTransferRecord> getTraceSpTransferRecord(@Param("refreshType")String refreshType,@Param("list") List<String> list);

	List<TransVo> getDraftAllTransVo(@Param("list") List<String> list,@Param("orderCategory")String orderCategory);

	// 物理删除
	@Delete("delete from trace_trans ${ew.customSqlSegment}")
	void realDelete(@Param(Constants.WRAPPER) Wrapper<TraceTrans> wrapper);
	/**
	 * 查询退单和缓存的数据
	 * @param oList
	 * @param gy
	 * @return
	 */
    List<TransVo> getOutAndReturnDraftReutrnGoodsTransVo(@Param("list") List<String> oList, @Param("orderCategory") String gy);

	List<SelectSpcdcoutStaticListVo> moreSpcdcStaticsData(@Param("getSpcdcOutStaticDto") GetSpcdcOutStaticDto getSpcdcOutStaticDto,@Param("offset") Integer offset,@Param("size") Integer size);


	Integer  moreSpcdcStaticsCount(@Param("getSpcdcOutStaticDto") GetSpcdcOutStaticDto getSpcdcOutStaticDto);

	/**
	 * 根据qrCode获取轮胎操作记录
	 * @param qrCodeList
	 * @param transType
	 * @param custType
	 * @return
	 */
	List<TraceTrans> getTraceTransListByQrCode(@Param("qrCodeList") List<String> qrCodeList, @Param("transType") String transType, @Param("custType") String custType);

	/**
	 * 根据qrCode获取轮胎操作记录
	 * @param qrCodeList
	 * @param transType
	 * @param custType
	 * @param gyDoNumber
	 * @return
	 */
	List<TraceTrans> getTraceTransListByQrCodeNew(@Param("qrCodeList") List<String> qrCodeList, @Param("transType") String transType, @Param("custType") String custType, @Param("gyDoNumber") String gyDoNumber);
}
