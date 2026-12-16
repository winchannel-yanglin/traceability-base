package com.winchannel.traceability.business.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CheckInAndOutDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSelectBindingDto;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.model.TraceSpTransferRecord;
import com.winchannel.traceability.commons.domain.traceability.model.TraceTrans;
import com.winchannel.traceability.commons.domain.traceability.vo.GetOrderNumberListVo;
import com.winchannel.traceability.commons.domain.traceability.vo.ScanDataVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
public interface TraceTransService extends IService<TraceTrans> {

    ResponseResult getInAndOutRecordList(GetSapCustnoListDto getSapCustnoListDto) throws Exception;

    void insertBatch(List<TraceTrans> traceTrans);

    void traceSyncToSap();

    void traceSyncToSftp();

    void traceSyncLinkToSap();

    void traceSyncLinkToSftp() throws Exception;

    List<ScanDataVo> getSapDnCodeList(GetDnCodeListDto getDnCodeListDto,String custType,String transType);

    ResponseResult delectTraceTrans(String dnCode) throws Exception;

    ResponseResult getRestTemplateByCustCode(GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto) throws Exception;

    ResponseResult getRestTemplateByOrderCode(GetRestTemplateByOrderCodeDto getRestTemplateByOrderCodeDto) throws Exception;

    /**
     * 获取封装得MultipartFile
     *
     * @param inputStream inputStream
     * @param fileName    fileName
     * @return MultipartFile
     */
     MultipartFile getMultipartFile(InputStream inputStream, String fileName);

    ResponseResult spDelectTraceTrans(GetDnCodeListDto getDnCodeListDto) throws JsonProcessingException;


    int customUpdateById(TraceTrans trans);

    int insertOne(TraceTrans traceTransBean);

    ResponseResult selectListByBarCode(GetSelectBindingDto getSelectBindingDto);

    Map<String,String> getTraceTransByStatistics(DataStatisticsDto dataStatisticsDto) throws JsonProcessingException;

    ResponseResult getPrintList(GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto) throws Exception;

    List<TraceSpTransferRecord> getTraceSpTransferRecord(String refreshType,List<String> list);

    ResponseResult deleteDraftQrCodeTraceTransData(CheckInAndOutDto checkInAndOut)throws Exception;

    /**
     * 查询当前登陆用户的退单数据
     * @param getRestTemplateByCustCodeDto
     * @return
     */
    ResponseResult getReturnGoodsByCustCode(GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto) throws Exception;

    /**
     * 根据订单号查询
     * @param getRestTemplateByOrderCodeDto
     * @return
     */
    ResponseResult getReturnGoodsDetailByOrderNo(GetRestTemplateByOrderCodeDto getRestTemplateByOrderCodeDto);

    /**
     * sp多仓出库记录查询
     * @param getSpcdcOutStaticDto
     * @return
     */
    ResponseResult moreSpcdcStatics(GetSpcdcOutStaticDto getSpcdcOutStaticDto);

    /**
     * 查询当前登陆用户的退单数据(不单独处理天猫订单数据)
     * @param getRestTemplateByCustCodeDto
     * @return
     */
    ResponseResult<GetOrderNumberListVo> getReturnGoodsByCustCodeNew(GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto) throws Exception;

    /**
     * 多仓信息 导出
     * @param getSpcdcOutStaticDto
     */
    void downloadMoreSpcdcData(GetSpcdcOutStaticDto getSpcdcOutStaticDto);

    boolean traceTransExist(String barcode, String qrCode);
}
