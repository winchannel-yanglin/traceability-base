package com.winchannel.traceability.business.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectCustomerGpsInfoDto;
import com.winchannel.traceability.commons.domain.traceability.model.RtmOrderTmMasterData;
import com.winchannel.traceability.commons.domain.traceability.vo.SelectCustomerGpsInfoVo;
import com.winchannel.traceability.commons.domain.traceability.vo.SelectScanNoOutAndCanceledRtmOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author dyq
 * @since 2022-10-24
 */
@Mapper
public interface RtmOrderTmMasterDataMapper extends BaseMapper<RtmOrderTmMasterData> {

    /**
     * 查询天猫待取消天猫订单信息
     * @param page
     * @param qw
     * @return
     */
    Page<RtmOrderTmMasterData> selectWaitingCancelRtmOrderTmMasterDataList(@Param("page") Page<RtmOrderTmMasterData> page, @Param(Constants.WRAPPER) Wrapper<RtmOrderTmMasterData> qw );

    Page<SelectScanNoOutAndCanceledRtmOrderVO> selectScanNoOutAndCanceledRtmOrderList(@Param("page") Page<RtmOrderTmMasterData> page);

    List<RtmOrderTmMasterData> selectAll(@Param(Constants.WRAPPER) Wrapper<RtmOrderTmMasterData> rtmOrderMasterDataQueryWrapper);

    String selectCustomerId(@Param("spSapId")String spSapId);

    SelectCustomerGpsInfoVo selectCustomerGpsInfo(@Param("orderNo")String orderNo);

}
