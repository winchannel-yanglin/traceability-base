package com.winchannel.traceability.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncTraceMaster;
import com.winchannel.traceability.commons.domain.traceability.model.TraceOrderOutPushLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;


/**
 * @Auther: zwq
 * @Date: 2024/08/29/17:27
 * @Description:
 */
@Mapper
public interface TraceOrderOutPushLogMapper extends BaseMapper<TraceOrderOutPushLog> {

        /**
         * 根据订单号查询出库推送记录
         * @param orderNo
         * @return
         */
        TraceOrderOutPushLog queryTraceOrderOutPushLogByOrder(@Param(value = "orderNo")String orderNo,@Param(value = "transType")String transType);

        /**
         * 批量查询
         * @param list
         */
        int insertBatch(List<TraceOrderOutPushLog> list);

        /**
         * 批量修改
         * @param list
         * @return
         */
        int batchUpdate(@Param(value = "list")List<String> list,@Param(value = "successFlag")String successFlag,@Param(value = "transType")String transType,@Param(value = "code")String code,@Param(value = "msg")String msg);

        /**
         * 获取待同步RTM订单列表
         * @param transType
         * @return
         */
        List<String> getWaitSyncTpOutOrderList(@Param(value = "transType")String transType);

        /**
         * 定时刷新标签打印Do单号
         * @param beginDate
         * @return
         */
        Integer autoRefreshLabelPrintDo();

        /**
         * 查询待处理条形码
         * @return
         */
        List<String> getWaitProcessBarCode();

        /**
         * 更新服务商操作记录
         */
        void updateWaitProcessInfo(@Param(value = "barCodeList")List<String> barCodeList);

        /**
         * 解绑 条码二维码绑定记录
         */
        void unbindTradeMdmQrCode(@Param(value = "barCodeList")List<String> barCodeList);

}
