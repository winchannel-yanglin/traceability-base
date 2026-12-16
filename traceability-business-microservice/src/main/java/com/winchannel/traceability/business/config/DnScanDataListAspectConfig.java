package com.winchannel.traceability.business.config;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.winchannel.traceability.business.service.IDnScanDataService;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.GetDnCodeListDto;
import com.winchannel.traceability.commons.domain.traceability.model.DnScanData;
import com.winchannel.traceability.commons.domain.traceability.vo.GetSapDnCodeListVo;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author dingyanqing
 * @site 仓库发货单查询请求日志切面
 * @company
 * @create 2022-07-01 9:57
 */
@Aspect
@Component
public class DnScanDataListAspectConfig {
    @Resource
    private IDnScanDataService iDnScanDataService;
    private static final Logger log = LoggerFactory.getLogger(DnScanDataListAspectConfig.class);
	/*@Pointcut("execution(* com.winchannel.traceability.*.service.impl.TraceMdmQrCodeServiceImpl.getSapDnCodeList(..)) ")
	public void includeMethod(){}*/
	// 自定义注解拦截方法  com.winchannel.traceability.commons.constant.DnScanListAspect
    @Pointcut("@annotation(com.winchannel.traceability.commons.constant.DnScanListAspect)")
    public void includeMethod(){}
    @AfterReturning(value = "includeMethod()", returning = "result")
    public void afterReturning(JoinPoint joinPoint, Object result){
        UserUtilVo currentUserData = UserUtil.getCurrentUserData();
        CustomerInfo customerInfo = currentUserData.getCustomerInfo();
        User user = currentUserData.getUser();

        GetDnCodeListDto dnCodeListDto = filterArgs(joinPoint.getArgs());
        String dnCode = dnCodeListDto.getDnCode();
        ResponseResult responseResult = (ResponseResult)result;
        log.info("DnScanDataListAspectConfig method result：{}",responseResult);
        if(BusinessCode.CODE_OK == responseResult.getCode() && responseResult.getData()!= null){
            Map<String,Object> resultMap =  (Map<String,Object>)responseResult.getData();
            if(resultMap.containsKey("list") && resultMap.get("list")!= null){
                List<GetSapDnCodeListVo> list = (List<GetSapDnCodeListVo>)resultMap.get("list");
                if(!CollectionUtils.isEmpty(list)){
                    int sum = 0;
                    for (GetSapDnCodeListVo getSapDnCodeListVo : list) {
                        int  intSum =  StringUtils.isEmpty(getSapDnCodeListVo.getSkuNum()) ? 0: Integer.valueOf((getSapDnCodeListVo.getSkuNum()));
                        sum = sum + intSum;
                    }
                    int scanSum = 0;
                    for (GetSapDnCodeListVo getSapDnCodeListVo : list) {
                       int  intScanSum =  StringUtils.isEmpty(getSapDnCodeListVo.getSkuNums()) ? 0: Integer.valueOf(getSapDnCodeListVo.getSkuNums());
                       scanSum = scanSum + intScanSum;
                    }
                    List<DnScanData> existDataList = iDnScanDataService.list(Wrappers.<DnScanData>lambdaQuery().eq(DnScanData::getGyDoNumber, dnCode)
                            .eq(DnScanData::getSpCode, customerInfo.getCustCode()));
                    if(!CollectionUtils.isEmpty(existDataList)){
                        //修改已扫的数据
                        for (DnScanData existData : existDataList) {
                            existData.setUpdatedTime(new Date());
                            existData.setScanNum(scanSum);
                            iDnScanDataService.updateById(existData);
                        }
                    }else{
                    // 新增数据
                        DnScanData dnScanData = new DnScanData();
                        dnScanData.setGyDoNumber(dnCode);
                        dnScanData.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                        dnScanData.setUpdatedTime(new Date());
                        dnScanData.setScanNum(scanSum);
                        dnScanData.setFactoryName(null);
                        dnScanData.setGpsId(null);
                        dnScanData.setNum(sum);
                        dnScanData.setSpCode(customerInfo.getCustCode());
                        dnScanData.setStatus("2");
                        dnScanData.setCreatedTime(new Date());
                        dnScanData.setCreatedBy(user.getCode());
                        iDnScanDataService.saveDnScanData(dnScanData);
                    }
                }
            }
        }

    }

    private GetDnCodeListDto  filterArgs(Object[] objects) {
        Object object = objects[0];
        GetDnCodeListDto dnCodeListDto =  (GetDnCodeListDto)object;
        return dnCodeListDto;
    }
}

