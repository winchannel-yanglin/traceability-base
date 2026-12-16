package com.winchannel.traceability.business.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CancelOrderBaseDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CheckInAndOutDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSelectBindingDto;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCode;
import com.winchannel.traceability.commons.domain.traceability.model.TraceTrans;
import com.winchannel.traceability.commons.response.ResponseResult;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
public interface TraceMdmQrCodeService extends IService<TraceMdmQrCode> {

    ResponseResult getCdcBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException;

    ResponseResult getAsynchronousCdcBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType);

    ResponseResult getSpBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException;
    ResponseResult cdcBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException;


    ResponseResult getDataStatistics(DataStatisticsDto dataStatisticsDto,String pageType) throws JsonProcessingException;

    /**
     * 售后订单退货统计列表查询
     * @param afterSaleReturnOrderDto
     * @param pageType
     * @return
     * @throws JsonProcessingException
     */
    ResponseResult queryAfterSaleReturnOrder(AfterSaleReturnOrderDto afterSaleReturnOrderDto,String pageType) throws JsonProcessingException;

    ResponseResult spCreateIn(SpCreateInTransDto spCreateInTransDto, String createType) throws Exception;
    //测试而用
    public ResponseResult get47GynumberResponseResult(List<TraceMdmQrCode> qrList);

    ResponseResult spCreateOut(SpCreateOutTransDto spCreateOutTransDto, String createType) throws Exception;

    ResponseResult spCreateOutNew(SpCreateOutTransDto spCreateOutTransDto, String createType) throws Exception;

    ResponseResult getSpReplace(GetSpReplaceDto getSpReplaceDto) throws Exception;

    void syncMdmData();

    ResponseResult getDnCodeList(GetDnCodeListDto getDnCodeListDto) throws JsonProcessingException;

    ResponseResult getCdcInDnCodeList(GetDnCodeListDto getDnCodeListDto) throws JsonProcessingException;

    ResponseResult getSapDnCodeList(GetDnCodeListDto getDnCodeListDto);

    TraceMdmQrCode selectByQrCode(String qrcode);

    ResponseResult getSelectBindingByQrCode(String urlQrCode);

    ResponseResult getSelectBindingByBrCode(String barCode);

    void downloadDataStatistics(DataStatisticsDto dataStatisticsDto) throws JsonProcessingException;

    ResponseResult getCheckInAndOutByBrCode(CheckInAndOutDto checkInAndOut);

    ResponseResult getCheckInAndOutByBrCodeNew(CheckInAndOutDto checkInAndOut);

    ResponseResult alertQueryTraceMdmQrCode();

    ResponseResult getSpCancellationOfOrder(GetSpCancellationOfOrderDto getSpCancellationOfOrderDto) throws JsonProcessingException;

    ResponseResult cancelOrderQueryQrOrBr(GetSelectBindingDto getSelectBindingDto) throws Exception;

    ResponseResult getSpCancellationOfOrderSingle(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto) throws JsonProcessingException;

    void syncProductionWeekByBarCode();

    void traceMasterSftp() throws Exception;
    void syncTraceMdmQrCodeVe() throws Exception;


    ResponseResult getSapDnCodeListToSP(GetDnCodeListDto getDnCodeListDto);

    void syncDataNumEmail();

    ResponseResult spConfirmOrder(SpConfirmToSpDto spConfirmToSpDto) throws JsonProcessingException;

    ResponseResult saveCdcBindingTrans(GetBindingQrCodeDto getBindingTransDto,String custType) throws JsonProcessingException;

    ResponseResult getCdcDataStatistics(CdcDataStatisticsDto cdcdataStatisticsDto, String pageType) throws JsonProcessingException;

    void downloadCdcDataStatistics(CdcDataStatisticsDto cdcDataStatisticsDto) throws JsonProcessingException;

    void downloadSpDataStatistics(DataStatisticsDto dataStatisticsDto) throws JsonProcessingException;

    void querySyncDataDateDiff(Integer dateDiffType);

    void qrCodeInsertBatch(List<TraceMdmQrCode> traceMdmQrCodeList);
    List<TraceTrans> getTraceTransList(List<String> barcodeList, String barcode, String transType, String custType);

     ResponseResult getFilter(List<QrCodeDto> list);

    void downloadLongTailDataStatistics(DataStatisticsDto dataStatisticsDto) throws JsonProcessingException;

    void downloadAfterSaleReturnOrder(AfterSaleReturnOrderDto afterSaleReturnOrderDto)throws JsonProcessingException;

    public ResponseResult scanQrCodeCache(ScanQrCodeCacheDto scanQrCodeCacheDto) throws Exception;

    /**
     * 经销商取消订单操作，根据订单号和扫描的二维码或条形码带出单挑数据
     * @param
     * @return
     */
    ResponseResult cancelSingleOrderQueryQrOrBr(CancelOrderBaseDto cancelOrderBaseDto) throws Exception;

    /**
     * 逐条扫码取消订单
     * @param getSpCancellationOfOrderSingleDto
     * @return
     */
    ResponseResult cancelSingleOrderSure(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto) throws JsonProcessingException;

    ResponseResult checkSingleOrderSure(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto) throws JsonProcessingException;

    /**
     * 整单退单使用新的方法
     * @param getSpCancellationOfOrderDto
     * @return
     */
    ResponseResult getSpCancellationOfOrderNew(GetSpCancellationOfOrderDto getSpCancellationOfOrderDto) throws JsonProcessingException;

    /**
     * 拉取售后退货订单信息
     * @param pullAfterSaleReturnOrderDto
     * @return
     */
    ResponseResult pullAfterSaleReturnOrder(PullAfterSaleReturnOrderDto pullAfterSaleReturnOrderDto);

    /**
     * 同步出库完成至RTM
     */
    void syncTpOrderOutToRtm();

    /**
     * 定时刷新标签打印Do单号
     * @param beginDate
     * @return
     */
    ResponseResult autoRefreshLabelPrintDo(String beginDate);

    /**
     * 第三方外运上传条码二维码数据自动更新
     * 1.仓库发给服务商未入库
     * 2.服务入库了，未售出（服务商未扫码出库，没有订单号记录）
     *
     * 举例说明：
     * 比如一条轮胎，条码是23008888，
     * 1.外运先把这个轮胎以发货单WA00000001 发给了北京，北京也做了入库。（未售出）
     * 2.北京又把这条轮胎退回了仓库。
     * 3。仓库又把这个轮胎以发货单WA00000002，发给了上海
     * 这时要以外运文件 WA00000002 为准，自动覆盖掉以前的记录。轮胎归在WA00000002，可以让上海做入库。
     */
    void thirdPartSyncBarCodeAutoUpdate();
}
