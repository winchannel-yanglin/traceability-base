package com.winchannel.traceability.business.service.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.business.enums.TpMasterDataSyncTypeEnum;
import com.winchannel.traceability.business.feign.EmailService;
import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.business.mapper.*;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.*;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.constant.DnScanListAspect;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.base.model.Base;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CancelOrderBaseDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CheckInAndOutDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSelectBindingDto;
import com.winchannel.traceability.commons.domain.checkinandout.vo.CheckInAndOutVo;
import com.winchannel.traceability.commons.domain.login.dto.CaculateDistanceDto;
import com.winchannel.traceability.commons.domain.messages.dto.SendEmailDto;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.domain.traceability.vo.*;
import com.winchannel.traceability.commons.domain.upload.vo.*;
import com.winchannel.traceability.commons.domain.user.model.CustomerGps;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.helper.JwtHelper;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.MD5Util;
import com.winchannel.traceability.commons.util.TypeUtil;
import lombok.extern.slf4j.Slf4j;
import net.sf.cglib.beans.BeanCopier;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
@Service
@Slf4j
public class TraceMdmQrCodeServiceImpl extends ServiceImpl<TraceMdmQrCodeMapper, TraceMdmQrCode> implements TraceMdmQrCodeService {
    @Autowired
    CheckInAndOutService checkInAndOutService;
    @Autowired
    TraceTransService traceTransService;
    @Autowired
    BaseCustomerInfoService iBaseCustomerInfoService;
    @Autowired
    BaseCustomerGpsService baseCustomerGpsService;
    @Autowired
    TraceMdmQrCodeRecordService traceMdmQrCodeRecordService;
    @Autowired
    TraceMdmQrCodeHashService traceMdmQrCodeHashService;
    @Resource
    SpeGyTraceSyncTraceMasterMapper speGyTraceSyncTraceMasterMapper;
    @Resource
    private SpeGyTraceSyncTraceMasterLogService speGyTraceSyncTraceMasterLogService;
    @Resource
    SpeGyTraceSyncQrcodeRecMapper speGyTraceSyncQrcodeRecMapper;
    @Resource
    TraceTransMapper traceTransMapper;
    @Autowired
    RetailerService retailerService;
    @Resource
    UserInfoService userInfoService;
    @Value("${webserverconfig.url}")
    public String webServerUrl;
    @Value("${webserverconfig.username}")
    public String webServerUserName;
    @Value("${webserverconfig.password}")
    public String webServerPassWord;
    @Value("${webserverconfig.gl}")
    public String webServerGl;
    @Resource
    TraceMdmQrCodeMapper traceMdmQrCodeMapper;
    @Autowired
    TraceProdMaterialService traceProdMaterialService;
    @Autowired
    TraceMdmProductService iTraceMdmProductService;
    @Autowired
    TraceMdmQrCodeHashService iTraceMdmQrCodeHashService;
    @Autowired
    AsyncService asyncService;
    @Autowired
    OrderNoRecordService orderNoRecordService;
    @Autowired
    TraceLableQrcodeService traceLableQrcodeService;
    @Autowired
    TraceLablePatternService traceLablePatternService;
    @Resource
    EmailService emailService;
    @Resource
    TransDataStatisticsService transDataStatisticsService;
    @Autowired
    TraceRtmOrderTimeRecordService traceRtmOrderTimeRecordService;
    @Autowired
    TraceMdmQrCodeService traceMdmQrCodeService;
    @Autowired
    TraceOrderOutPushLogMapper traceOrderOutPushLogMapper;

    @Autowired
    private SpeGyTraceSftpAnalysisLogMapper sftpAnalysisLogMapper;
    @Autowired
    private SpeGyTraceSftpAnalysisLogDetailMapper sftpAnalysisLogDetailMapper;

    @Value("${emailToUserErrorData}")
    private String emailToUserErrorData;
    @Value("${emailToUser}")
    private String emailToUser;
    @Value("${emailUser}")
    private String emailUser;

    @Value("${traceMasterPath}")
    private String traceMasterPath;

    @Value("${traceMasterReamrkPath}")
    private String traceMasterReamrkPath;

    @Value("${emailWarehouselink}")
    private String emailWarehouselink;

    @Value("${httpClient.url}")
    public String httpClientUrl;

    @Resource
    TraceProdMaterialMapper traceProdMaterialMapper;

    @Resource
    FileSystemService fileSystemService;
    private static Map<String, String> entityTypeMap = new HashMap<>();

    @Autowired
    private XmlParserHandler xmlParserHandler;

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @Autowired
    RtmOrderMasterDataService rtmOrderMasterDataService;

    @Resource
    RtmOrderMasterDataMapper rtmOrderMasterDataMapper;

    @Autowired
    RtmOrderMasterDataDetailsService rtmOrderMasterDataDetailsService;

    @Autowired
    TailInteractiveService tailInteractiveService;
    @Resource
    private TraceMdmQrCodeVerService traceMdmQrCodeVerService;

    @Resource
    private RtmOrderTmMasterDataMapper rtmOrderTmMasterDataMapper;
    @Resource
    private ISpoutTraceTransService iSpoutTraceTransService;

    //订单类型
    private static final List<String> orderTypeList = Arrays.asList("1", "2", "3", "4");

    //第三方订单类型
    private static final List<String> tpOrderTypeList = Arrays.asList("2", "3", "4");

    //第三方订单状态 -待取消/取消成功
    private static final List<String> tpOrderStatusList = Arrays.asList("21", "22", "23","24","14","15","16","28","29");

    //数字正则校验
    private static final String regex = "^[0-9]*$";

    @Override
    @Transactional
    public ResponseResult getCdcBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException {
        User user = UserUtil.getUserData().getUser();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String usetName = user.getCode();
        String userCustName = infoBean.getCustName();
        String userCustCode = infoBean.getCustCode();
        Map<String, String> map = new HashMap<>();
        if (getBindingTransDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        //校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.getFilter(getBindingTransDto.getList());
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //CDC校验
        if (StringUtils.isBlank(getBindingTransDto.getDnCode())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2021);
        }
        if (StringUtils.isBlank(getBindingTransDto.getSpCode())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2024);
        }
        if (StringUtils.isBlank(getBindingTransDto.getSpName())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2025);
        }
        //校验当前登录人
//        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, custType, userCustName);
//        if (!customerInfoResponse.isResult()) {
//            return customerInfoResponse;
//        }
//        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
//        //询仓库ID是否属于当前登录人
//        ResponseResult gpsBean = this.getGpsBean(getBindingTransDto.getCustomerGpsId(), customerInfo.getId());
//        if (!gpsBean.isResult()) {
//            return gpsBean;
//        }
        //登录人为CDC时校验传的spCode身份
        ResponseResult customerInfo1 = this.getCustomerInfo(getBindingTransDto.getSpCode(), Constant.USER_TYPE.SUER_SP, getBindingTransDto.getSpName());
        if (!customerInfo1.isResult()) {
            return customerInfo1;
        }
        //根据货单查看历史数据与当前传入的sp是否相同
//        QueryWrapper QrCodesQueryWrapper = new QueryWrapper();
//        QrCodesQueryWrapper.eq("gy_do_number", getBindingTransDto.getDnCode());
//        List<TraceMdmQrCode> traceMdmQrCodes = this.baseMapper.selectList(QrCodesQueryWrapper);
//        if (!traceMdmQrCodes.isEmpty()) {
//            //校验传入的sp是否和历史数据是一个sp
//            CustomerInfo bean_ = (CustomerInfo) customerInfo1.getData();
//            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
//            if (!traceMdmQrCode.getSpCode().equalsIgnoreCase(bean_.getCustCode())) {
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2039);
//            }
//            //校验传入的cdc是否和历史数据是一个cdc
//            QueryWrapper traceTransQueryWrapper = new QueryWrapper();
//            traceTransQueryWrapper.eq("gy_do_number", getBindingTransDto.getDnCode());
//            traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
//            traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
//            List<TraceTrans> traceTransList_ = this.traceTransService.list(traceTransQueryWrapper);
//            if (!traceTransList_.isEmpty()) {
//                TraceTrans traceTrans = traceTransList_.get(0);
//                if (!customerInfo.getCustCode().equalsIgnoreCase(traceTrans.getSapCustno())) {
//                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2042);
//                }
//            }
//        }
        List<TraceMdmQrCode> traceMdmQrCodeList = new ArrayList<>();
        List<TraceTrans> traceTransList = new ArrayList();
        List<String> barcodeList = new ArrayList();
        List<String> qrcodeList = new ArrayList();
        getBindingTransDto.getList().stream().forEach(x -> {
            map.put(x.getQrCode(), x.getBarCode());
        });
        ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.YES, Constant.COMPLETEFLAG.COMPLETEFLAGNO, Constant.TRANSTYPE.OUT);
        if (!checkInAndOut1.isResult()) {
            return checkInAndOut1;
        }
        List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
        checkInAndOutVoList.forEach(x -> {
            //绑定关系表
            TraceMdmQrCode traceMdmQrCode = new TraceMdmQrCode();
            traceMdmQrCode.setBeadBarcode(x.getBarCode());
            traceMdmQrCode.setQrCode(x.getQrCode());
            traceMdmQrCode.setReplacementQrCode(x.getQrCode());
            traceMdmQrCode.setGyDoNumber(getBindingTransDto.getDnCode());
            traceMdmQrCode.setTimestamp(String.valueOf(new Date().getTime()));
            traceMdmQrCode.setSpCode(getBindingTransDto.getSpCode());
            traceMdmQrCode.setSpName(getBindingTransDto.getSpName());
            traceMdmQrCode.setSource(Constant.SOURCE.WAREHOUSE_LINK);
            traceMdmQrCode.setCreatedBy(usetName);
            traceMdmQrCode.setSkuCode(x.getSkuCode());
            traceMdmQrCode.setSapMaterialNumber(x.getSkuCode());
            traceMdmQrCode.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPE);
            //添加记录
            TraceTrans traceTrans = new TraceTrans();
            traceTrans.setQrCode(x.getQrCode());
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setCustName(userCustName);
            traceTrans.setCustType(custType);
            traceTrans.setTransType(Constant.TRANSTYPE.OUT);
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setCreatedBy(usetName);
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTrans.setCustomerGpsId(getBindingTransDto.getCustomerGpsId());
            traceTrans.setVersion(0);
            traceTrans.setBeadBarcode(x.getBarCode());
            traceTrans.setGyDoNumber(getBindingTransDto.getDnCode());
            traceTrans.setSkuCode(x.getSkuCode());
            traceTrans.setLinkType(Constant.LINKTYPE.CDCBINDINGLINK);
            barcodeList.add(x.getBarCode());
            qrcodeList.add(x.getQrCode());
            //绑定关系集合
            traceMdmQrCodeList.add(traceMdmQrCode);
            //添加记录集合
            traceTransList.add(traceTrans);
        });
        //批量查询brCode/qrCode历史绑定关系
//        List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.baseMapper.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
        //为解决查询时sql参数大于2100报错问题，暂时进行分开查询（qrcode、barcode）
        List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
        if (!qrCodeListByQrCodeOrBrCode.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-getBindingTrans 开始更新： " + qrCodeListByQrCodeOrBrCode);
            //历史绑定关系的brCode集合
            List<String> brCode = qrCodeListByQrCodeOrBrCode.stream().map(TraceMdmQrCode::getBeadBarcode).collect(Collectors.toList());
            //查询历史绑定关系的brCode是否有出库记录
            List<TraceTrans> traceTransBeanLists = this.getTraceTransList(brCode, null, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            if (!traceTransBeanLists.isEmpty()) {
                //对比有出库记录的brCode与当前操作的货单是否是一个
                List<String> brError = traceTransBeanLists.stream().filter(item -> !getBindingTransDto.getDnCode().equals(item.getGyDoNumber())).map(t -> t.getBeadBarcode()).collect(Collectors.toList());
                if (!brError.isEmpty()) {
                    //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2049, brError);
                    //这里不再返回错误信息而是将之前的出库单信息、经销商出入库信息全部删除
                    log.info("对比有出库记录的brCode与当前操作的货单不是同一个数据：{}", brError);
                    traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery().in(TraceTrans::getBeadBarcode, brError));
                    // 删除二维码qrcode信息
                    this.baseMapper.delete(Wrappers.<TraceMdmQrCode>lambdaQuery().in(TraceMdmQrCode::getBeadBarcode, brError));
                    //删除brCode 中的集合信息
                    brCode.removeAll(brError);
                    // 将查询出的tracetrans记录去掉已删除的traceTrans
                    List<TraceTrans> filterTransList = traceTransBeanLists.stream().filter(transDb -> !brError.contains(transDb.getBeadBarcode())).collect(Collectors.toList());
                    traceTransBeanLists = filterTransList;
                }
            }
            if (!CollectionUtils.isEmpty(brCode)) {
                QueryWrapper updateQw = new QueryWrapper();
                TraceMdmQrCode TraceMdmQrCodeBean = new TraceMdmQrCode();
                TraceMdmQrCodeBean.setGyDoNumber(getBindingTransDto.getDnCode());
                TraceMdmQrCodeBean.setSpCode(getBindingTransDto.getSpCode());
                TraceMdmQrCodeBean.setSpName(getBindingTransDto.getSpName());
                TraceMdmQrCodeBean.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPE);
                TraceMdmQrCodeBean.setCreatedBy(usetName);
                updateQw.in("bead_barcode", brCode);
                this.baseMapper.update(TraceMdmQrCodeBean, updateQw);
            }
            //筛选出新增的记录
            List<TraceMdmQrCode> traceMdmQrCodeList_ = traceMdmQrCodeList.stream().filter(item -> !brCode.contains(item.getBeadBarcode())).collect(Collectors.toList());
            if (!traceMdmQrCodeList_.isEmpty()) {
                //绑定关系
                this.qrCodeInsertBatch(traceMdmQrCodeList_);
            }
            //筛选出新增的记录
            List<String> beadBarcodeList = traceTransBeanLists.stream().map(TraceTrans::getBeadBarcode).collect(Collectors.toList());
            List<TraceTrans> traceTransBeanList = traceTransList.stream().filter(item -> !beadBarcodeList.contains(item.getBeadBarcode())).collect(Collectors.toList());
            if (traceTransBeanList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2051);
            }
            //添加记录
            this.traceTransService.insertBatch(traceTransBeanList);
            //确定后删除缓存数据
            traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery()
                    .in(TraceTrans::getQrCode, qrcodeList)
                    .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                    .eq(TraceTrans::getCustType, Constant.USER_TYPE.USER_CDC)
                    .eq(TraceTrans::getGyDoNumber, getBindingTransDto.getDnCode()));
            return new ResponseResult();
        }
        //绑定关系
        this.qrCodeInsertBatch(traceMdmQrCodeList);
        //添加记录
        this.traceTransService.insertBatch(traceTransList);
        //确定后删除缓存数据
        traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery()
                .in(TraceTrans::getQrCode, qrcodeList)
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                .eq(TraceTrans::getCustType, Constant.USER_TYPE.USER_CDC)
                .eq(TraceTrans::getGyDoNumber, getBindingTransDto.getDnCode()));
        return new ResponseResult();
    }


    @Override
    public ResponseResult getAsynchronousCdcBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType) {
        Map<String, Object> retData = new HashMap<String, Object>();
        String lockkey = "schedule_binding:userCode_";
        String dnkey = "schedule_binding:dnCode_";
        String value = UUID.randomUUID().toString();
        try {
            UserUtilVo userData = UserUtil.getUserData();
            CustomerInfo customerInfo = userData.getCustomerInfo();
            lockkey += customerInfo.getCustCode();
            if (!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 30, TimeUnit.SECONDS)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2098);
            }
            retData.put("getBindingTransDto", getBindingTransDto);
            retData.put("mobile", userData.getUser().getMobile());
            stringRedisTemplate.opsForValue().set(dnkey + getBindingTransDto.getDnCode(), new cn.hutool.json.JSONObject(retData).toString(), JwtHelper.EXPIRATION_ONE_HOUR, TimeUnit.SECONDS);
            if (StringUtils.isBlank(stringRedisTemplate.opsForValue().get(dnkey + getBindingTransDto.getDnCode()))) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.MES_FAIL);
            }
            ExecutorService executor = Executors.newCachedThreadPool();
            String finalLockkey = lockkey;
            executor.submit(() -> this.getNewCdcBindingTrans(getBindingTransDto, custType, value, finalLockkey, dnkey, userData));
            return new ResponseResult();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }


    public void getNewCdcBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType, String value, String lockkey, String dnKey, UserUtilVo userData) {
        List<ResponseResult> errorList = new ArrayList();
        try {
            User user = userData.getUser();
            CustomerInfo infoBean = userData.getCustomerInfo();
            String usetName = user.getCode();
            String userCustName = infoBean.getCustName();
            String userCustCode = infoBean.getCustCode();
            Map<String, String> map = new HashMap<>();
            if (getBindingTransDto.getList().isEmpty()) {
                errorList.add(new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040));
                return;
            }
            //校验当前二维码条形码是否有重复
            ResponseResult filterResult = this.getFilter(getBindingTransDto.getList());
            if (!filterResult.isResult()) {
                errorList.add(filterResult);
                return;
            }
            //CDC校验
            if (StringUtils.isBlank(getBindingTransDto.getDnCode())) {
                errorList.add(new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2021));
                return;
            }
            if (StringUtils.isBlank(getBindingTransDto.getSpCode())) {
                errorList.add(new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2024));
                return;
            }
            if (StringUtils.isBlank(getBindingTransDto.getSpName())) {
                errorList.add(new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2025));
                return;
            }
            //校验当前登录人
//        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, custType, userCustName);
//        if (!customerInfoResponse.isResult()) {
//            return customerInfoResponse;
//        }
//        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
//        //询仓库ID是否属于当前登录人
//        ResponseResult gpsBean = this.getGpsBean(getBindingTransDto.getCustomerGpsId(), customerInfo.getId());
//        if (!gpsBean.isResult()) {
//            return gpsBean;
//        }
            //登录人为CDC时校验传的spCode身份
            ResponseResult customerInfo1 = this.getCustomerInfo(getBindingTransDto.getSpCode(), Constant.USER_TYPE.SUER_SP, getBindingTransDto.getSpName());
            if (!customerInfo1.isResult()) {
                errorList.add(customerInfo1);
                return;
            }
            //根据货单查看历史数据与当前传入的sp是否相同
//        QueryWrapper QrCodesQueryWrapper = new QueryWrapper();
//        QrCodesQueryWrapper.eq("gy_do_number", getBindingTransDto.getDnCode());
//        List<TraceMdmQrCode> traceMdmQrCodes = this.baseMapper.selectList(QrCodesQueryWrapper);
//        if (!traceMdmQrCodes.isEmpty()) {
//            //校验传入的sp是否和历史数据是一个sp
//            CustomerInfo bean_ = (CustomerInfo) customerInfo1.getData();
//            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
//            if (!traceMdmQrCode.getSpCode().equalsIgnoreCase(bean_.getCustCode())) {
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2039);
//            }
//            //校验传入的cdc是否和历史数据是一个cdc
//            QueryWrapper traceTransQueryWrapper = new QueryWrapper();
//            traceTransQueryWrapper.eq("gy_do_number", getBindingTransDto.getDnCode());
//            traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.USER_CDC);
//            traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
//            List<TraceTrans> traceTransList_ = this.traceTransService.list(traceTransQueryWrapper);
//            if (!traceTransList_.isEmpty()) {
//                TraceTrans traceTrans = traceTransList_.get(0);
//                if (!customerInfo.getCustCode().equalsIgnoreCase(traceTrans.getSapCustno())) {
//                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2042);
//                }
//            }
//        }
            List<TraceMdmQrCode> traceMdmQrCodeList = new ArrayList<>();
            List<TraceTrans> traceTransList = new ArrayList();
            List<String> barcodeList = new ArrayList();
            List<String> qrcodeList = new ArrayList();
            getBindingTransDto.getList().stream().forEach(x -> {
                map.put(x.getQrCode(), x.getBarCode());
            });
            ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.YES, Constant.COMPLETEFLAG.COMPLETEFLAGNO, Constant.TRANSTYPE.OUT);
            if (!checkInAndOut1.isResult()) {
                errorList.add(checkInAndOut1);
                return;
            }
            List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
            checkInAndOutVoList.forEach(x -> {
                //绑定关系表
                TraceMdmQrCode traceMdmQrCode = new TraceMdmQrCode();
                traceMdmQrCode.setBeadBarcode(x.getBarCode());
                traceMdmQrCode.setQrCode(x.getQrCode());
                traceMdmQrCode.setReplacementQrCode(x.getQrCode());
                traceMdmQrCode.setGyDoNumber(getBindingTransDto.getDnCode());
                traceMdmQrCode.setTimestamp(String.valueOf(new Date().getTime()));
                traceMdmQrCode.setSpCode(getBindingTransDto.getSpCode());
                traceMdmQrCode.setSpName(getBindingTransDto.getSpName());
                traceMdmQrCode.setSource(Constant.SOURCE.WAREHOUSE_LINK);
                traceMdmQrCode.setCreatedBy(usetName);
                traceMdmQrCode.setSkuCode(x.getSkuCode());
                traceMdmQrCode.setSapMaterialNumber(x.getSkuCode());
                //添加记录
                TraceTrans traceTrans = new TraceTrans();
                traceTrans.setQrCode(x.getQrCode());
                traceTrans.setSapCustno(userCustCode);
                traceTrans.setCustName(userCustName);
                traceTrans.setCustType(custType);
                traceTrans.setTransType(Constant.TRANSTYPE.OUT);
                traceTrans.setTimeStamp(DateUtil.getDate());
                traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
                traceTrans.setCreatedTime(new Date());
                traceTrans.setCreatedBy(usetName);
                traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                traceTrans.setCustomerGpsId(getBindingTransDto.getCustomerGpsId());
                traceTrans.setVersion(0);
                traceTrans.setBeadBarcode(x.getBarCode());
                traceTrans.setGyDoNumber(getBindingTransDto.getDnCode());
                traceTrans.setSkuCode(x.getSkuCode());
                traceTrans.setLinkType(Constant.LINKTYPE.CDCBINDINGLINK);
                barcodeList.add(x.getBarCode());
                qrcodeList.add(x.getQrCode());
                //绑定关系集合
                traceMdmQrCodeList.add(traceMdmQrCode);
                //添加记录集合
                traceTransList.add(traceTrans);
            });
            //批量查询brCode/qrCode历史绑定关系
//            List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.baseMapper.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
            //为解决查询时sql参数大于2100报错问题，暂时进行分开查询（qrcode、barcode）
            List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
            if (!qrCodeListByQrCodeOrBrCode.isEmpty()) {
                log.info("TraceMdmQrCodeServiceImpl-getBindingTrans 开始更新： " + qrCodeListByQrCodeOrBrCode);
                //历史绑定关系的brCode集合
                List<String> brCode = qrCodeListByQrCodeOrBrCode.stream().map(TraceMdmQrCode::getBeadBarcode).collect(Collectors.toList());
                //查询历史绑定关系的brCode是否有出库记录
                List<TraceTrans> traceTransBeanLists = this.getTraceTransList(brCode, null, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
                if (!traceTransBeanLists.isEmpty()) {
                    //对比有出库记录的brCode与当前操作的货单是否是一个
                    List<String> brError = traceTransBeanLists.stream().filter(item -> !getBindingTransDto.getDnCode().equals(item.getGyDoNumber())).map(t -> t.getBeadBarcode()).collect(Collectors.toList());
                    if (!brError.isEmpty()) {
                        errorList.add(new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2049, brError));
                        return;
                    }
                }
                QueryWrapper updateQw = new QueryWrapper();
                TraceMdmQrCode TraceMdmQrCodeBean = new TraceMdmQrCode();
                TraceMdmQrCodeBean.setGyDoNumber(getBindingTransDto.getDnCode());
                TraceMdmQrCodeBean.setSpCode(getBindingTransDto.getSpCode());
                TraceMdmQrCodeBean.setSpName(getBindingTransDto.getSpName());
                updateQw.in("bead_barcode", brCode);
                this.baseMapper.update(TraceMdmQrCodeBean, updateQw);
                //筛选出新增的记录
                List<TraceMdmQrCode> traceMdmQrCodeList_ = traceMdmQrCodeList.stream().filter(item -> !brCode.contains(item.getBeadBarcode())).collect(Collectors.toList());
                if (!traceMdmQrCodeList_.isEmpty()) {
                    //绑定关系
                    this.qrCodeInsertBatch(traceMdmQrCodeList_);
                }
                //筛选出新增的记录
                List<String> beadBarcodeList = traceTransBeanLists.stream().map(TraceTrans::getBeadBarcode).collect(Collectors.toList());
                List<TraceTrans> traceTransBeanList = traceTransList.stream().filter(item -> !beadBarcodeList.contains(item.getBeadBarcode())).collect(Collectors.toList());
                if (traceTransBeanList.isEmpty()) {
                    errorList.add(new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2051));
                    stringRedisTemplate.delete(dnKey + getBindingTransDto.getDnCode());
                    return;
                }
                //添加记录
                this.traceTransService.insertBatch(traceTransBeanList);
                return;
            }
            //绑定关系
            this.qrCodeInsertBatch(traceMdmQrCodeList);
            //添加记录
            this.traceTransService.insertBatch(traceTransList);
            stringRedisTemplate.delete(dnKey + getBindingTransDto.getDnCode());
        } catch (Exception e) {
            e.printStackTrace();
            //手动回滚事务
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            SendEmailDto sendEmailDto = new SendEmailDto();
            sendEmailDto.setMessageToUser(emailWarehouselink);
            sendEmailDto.setMessageTitle(Constant.SOURCE.WAREHOUSE_LINK);
            sendEmailDto.setMessageContent("error" + e);
            log.info("TraceMdmQrCodeServiceImpl-getBindingTrans-email catch start");
            emailService.sendEmailMessages(sendEmailDto);
            log.error("TraceMdmQrCodeServiceImpl-getBindingTrans error" + e);
        } finally {
            if (!errorList.isEmpty()) {
                log.error("TraceMdmQrCodeServiceImpl---getBindingTrans---errorList" + errorList);
                SendEmailDto sendEmailDto = new SendEmailDto();
                sendEmailDto.setMessageToUser(emailWarehouselink);
                sendEmailDto.setMessageTitle(Constant.SOURCE.WAREHOUSE_LINK);
                sendEmailDto.setMessageContent(errorList.toString());
                log.info("TraceMdmQrCodeServiceImpl-getBindingTrans-email finally start");
                emailService.sendEmailMessages(sendEmailDto);
            }
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }


    @Override
    @Transactional
    public ResponseResult getSpBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException {
        User user = UserUtil.getUserData().getUser();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String usetName = user.getCode();
        String userCustName = infoBean.getCustName();
        String userCustCode = infoBean.getCustCode();
        Map<String, String> map = new HashMap<>();
        if (getBindingTransDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        //校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.getFilter(getBindingTransDto.getList());
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //校验当前登录人
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, custType, userCustName);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(getBindingTransDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }
        //当前登录人为sp的时候spCode和spName取当前登录人的
        getBindingTransDto.setSpCode(userCustCode);
        getBindingTransDto.setSpName(userCustName);
        List<TraceMdmQrCode> traceMdmQrCodeList = new ArrayList<>();
        List<TraceTrans> traceTransList = new ArrayList();
        List<String> barcodeList = new ArrayList();
        List<String> qrcodeList = new ArrayList();
        getBindingTransDto.getList().stream().forEach(x -> {
            map.put(x.getQrCode(), x.getBarCode());
        });
        ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.YES, Constant.COMPLETEFLAG.COMPLETEFLAGNO, Constant.TRANSTYPE.BINDING);
        if (!checkInAndOut1.isResult()) {
            return checkInAndOut1;
        }
        List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
        checkInAndOutVoList.forEach(x -> {
            //绑定关系表
            TraceMdmQrCode traceMdmQrCode = new TraceMdmQrCode();
            traceMdmQrCode.setBeadBarcode(x.getBarCode());
            traceMdmQrCode.setQrCode(x.getQrCode());
            traceMdmQrCode.setReplacementQrCode(x.getQrCode());
            traceMdmQrCode.setGyDoNumber(Constant.SOURCE.SP_LINK);
            traceMdmQrCode.setTimestamp(String.valueOf(new Date().getTime()));
            traceMdmQrCode.setSpCode(getBindingTransDto.getSpCode());
            traceMdmQrCode.setSpName(getBindingTransDto.getSpName());
            traceMdmQrCode.setSource(Constant.SOURCE.SP_LINK);
            traceMdmQrCode.setCreatedBy(usetName);
            traceMdmQrCode.setSkuCode(x.getSkuCode());
            traceMdmQrCode.setSapMaterialNumber(x.getSkuCode());
            traceMdmQrCode.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPE);
            //添加记录
            TraceTrans traceTrans = new TraceTrans();
            traceTrans.setQrCode(x.getQrCode());
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setCustName(userCustName);
            traceTrans.setCustType(custType);
            traceTrans.setTransType(Constant.TRANSTYPE.IN);
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setCreatedBy(usetName);
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTrans.setCustomerGpsId(getBindingTransDto.getCustomerGpsId());
            traceTrans.setVersion(0);
            traceTrans.setBeadBarcode(x.getBarCode());
            traceTrans.setGyDoNumber(getBindingTransDto.getDnCode());
            traceTrans.setSkuCode(x.getSkuCode());
            traceTrans.setLinkType(Constant.LINKTYPE.SPBINDINGLINK);
            barcodeList.add(x.getBarCode());
            qrcodeList.add(x.getQrCode());
            //绑定关系集合
            traceMdmQrCodeList.add(traceMdmQrCode);
            //添加记录集合
            traceTransList.add(traceTrans);
        });
        //批量查询brCode/qrCode是否存在
//        ResponseResult responseResult = this.selectTraceMdmQrCodeByBarcode(barcodeList, qrcodeList);
//        if (!responseResult.isResult()) {
//            return responseResult;
//        }
//        List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.baseMapper.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
        //为解决查询时sql参数大于2100报错问题，暂时进行分开查询（qrcode、barcode）
        List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
        if (!qrCodeListByQrCodeOrBrCode.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2016, qrCodeListByQrCodeOrBrCode);
        }
        //绑定关系
        this.qrCodeInsertBatch(traceMdmQrCodeList);
        //添加记录
        this.traceTransService.insertBatch(traceTransList);
        return new ResponseResult(null);
    }

    /**
     * cdc 绑定入库操作
     *
     * @param getBindingTransDto
     * @param custType
     * @return
     * @throws JsonProcessingException
     */
    @Transactional
    public ResponseResult cdcBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException {
        User user = UserUtil.getUserData().getUser();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String usetName = user.getCode();
        String userCustName = infoBean.getCustName();
        String userCustCode = infoBean.getCustCode();
        // 校验数据
        LambdaQueryWrapper<TraceMdmQrCode> qrWrapper = new LambdaQueryWrapper<>();
        qrWrapper.eq(TraceMdmQrCode::getGyDoNumber, getBindingTransDto.getDnCode());
        qrWrapper.eq(TraceMdmQrCode::getSource, Constant.SOURCE.WAREHOUSE_LINK);
        List<TraceMdmQrCode> traceMdmQrCodeListDb = this.baseMapper.selectList(qrWrapper);
        if (traceMdmQrCodeListDb.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2113);
        }
        //判断出入库记录信息(同事判断了当前用户是否是转库时的操作人员)
        List<TraceTrans> traceTransListDb = traceTransService.list(Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getGyDoNumber, getBindingTransDto.getDnCode())
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.SPOUT)
                .eq(TraceTrans::getSapCustno, userCustCode));
        if (CollectionUtils.isEmpty(traceTransListDb)) {
            log.info("TraceMdmQrCodeServiceImpl-getCdcInDnCodeList traceTransList is empty : ");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2113);
        }
        //获取gpsId
        TraceTrans traceTransDB = traceTransListDb.get(0);
        Integer customerGpsId = traceTransDB.getCustomerGpsId();
        //新增traceTRans数据
        List<TraceTrans> traceTransList = new ArrayList<>();
        traceMdmQrCodeListDb.forEach(x -> {
            //绑定关系表
            x.setTimestamp(String.valueOf(new Date().getTime()));
            x.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPE);
            this.updateById(x);
            //添加记录
            TraceTrans traceTrans = new TraceTrans();
            traceTrans.setQrCode(x.getQrCode());
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setCustName(userCustName);
            //cdc
            traceTrans.setCustType(custType);
            traceTrans.setTransType(Constant.TRANSTYPE.IN);
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setCreatedBy(usetName);
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            //页面不传则从数据库中取值
            traceTrans.setCustomerGpsId(getBindingTransDto.getCustomerGpsId() == null ? customerGpsId : getBindingTransDto.getCustomerGpsId());
            traceTrans.setVersion(0);
            traceTrans.setBeadBarcode(x.getBeadBarcode());
            traceTrans.setGyDoNumber(getBindingTransDto.getDnCode());
            traceTrans.setSkuCode(x.getSkuCode());
            traceTrans.setLinkType(Constant.LINKTYPE.CDCBINDINGLINK);
            //添加记录集合
            traceTransList.add(traceTrans);
        });
        //添加记录
        this.traceTransService.insertBatch(traceTransList);
        //删除转库记录信息
        List<Integer> transTraceIds = traceTransListDb.stream().map(TraceTrans::getTransId).collect(Collectors.toList());
        traceTransService.removeByIds(transTraceIds);
        return new ResponseResult(null);
    }


    @Override
    @Transactional
    public ResponseResult spCreateIn(SpCreateInTransDto spCreateInTransDto, String createType) throws Exception {
        log.info("TraceMdmQrCodeServiceImpl-spCreateIn 请求: " + spCreateInTransDto);
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String custName = infoBean.getCustName();
        String name = UserUtil.getUserData().getUser().getCode();
        QueryWrapper qrCodeQueryWrapper = new QueryWrapper();
        //英文字母转大写
        spCreateInTransDto.setDnCode(spCreateInTransDto.getDnCode().toUpperCase());
        //查询dnCode下所有信息
        if (getCdcRdcLink(spCreateInTransDto.getDnCode())) {
            //中外运查询
            qrCodeQueryWrapper.eq("grouping_qr_code", spCreateInTransDto.getDnCode());
        } else {
            //sap查询
            qrCodeQueryWrapper.eq("gy_do_number", spCreateInTransDto.getDnCode());
        }
        List<TraceMdmQrCode> qrList = this.baseMapper.selectList(qrCodeQueryWrapper);
        if (qrList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2073);
        }
        /*// 过滤包含gyNumber的开头为47的数据 zga改功能可能增加响应时间
        ResponseResult errorData = get47GynumberResponseResult(qrList);
        if (errorData != null) {
            return errorData;
        }*/
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.SUER_SP, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //扫码枪校验仓库是否属于当前登录人
        if (Constant.LOCATION.LOCATION_YES.equals(createType)) {
            //查询仓库id是否属于当前登录人
            ResponseResult gpsBean = this.getGpsBean(spCreateInTransDto.getCustomerGpsId(), customerInfo.getId());
            if (!gpsBean.isResult()) {
                return gpsBean;
            }
            //查询仓库类型，非主仓则进行提示
            BaseCustomerGps baseCustomerGps = (BaseCustomerGps) gpsBean.getData();
            if (!(Constant.PERMISSION_TYPE.IN_PERMISSION.equalsIgnoreCase(baseCustomerGps.getPermissionType())
                    || Constant.PERMISSION_TYPE.OUT_IN_PERMISSION.equalsIgnoreCase(baseCustomerGps.getPermissionType()))) {
                return new ResponseResult<>(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2125);
            }
        }
        //推送SAP(目前注销)
        if (Constant.SAPFLAG.SAPFLAG_YES.equals(spCreateInTransDto.getSapFlag())) {
            Map<String, String> errorMap = new HashMap<>();
            if (getCdcRdcLink(spCreateInTransDto.getDnCode())) {
                //key为中外运货单+sap货单+sku value为sku的数量
                Map<String, Long> skuMap = qrList.stream().collect(Collectors.groupingBy(x -> x.getGroupingQrCode() + "_" + x.getGyDoNumber() + "_" + x.getSkuCode(), Collectors.counting()));
                List<String> dn = qrList.stream().map(TraceMdmQrCode::getGyDoNumber).collect(Collectors.toList());
                List<String> dn_ = dn.stream().distinct().collect(Collectors.toList());
                //异步执行
                errorMap = asyncService.getSapSynchronizationNew(dn_, skuMap, spCreateInTransDto.getDnCode(), Constant.DNCODETYPE.DNCODETYPE_WY);
                //errorMap = asyncService.getSapSynchronization(dn_,skuMap,spCreateInTransDto.getDnCode(),Constant.DNCODETYPE.DNCODETYPE_WY);
            } else {
                List<String> dn_ = new ArrayList<>();
                dn_.add(spCreateInTransDto.getDnCode());
                //key为sku value为sku的数量
                Map<String, Long> skuMap = qrList.stream().collect(Collectors.groupingBy(x -> x.getGyDoNumber() + "_" + x.getSkuCode(), Collectors.counting()));
                //异步执行
                errorMap = asyncService.getSapSynchronizationNew(dn_, skuMap, spCreateInTransDto.getDnCode(), Constant.DNCODETYPE.DNCODETYPE_SAP);
                //errorMap = asyncService.getSapSynchronization(dn_,skuMap,spCreateInTransDto.getDnCode(),Constant.DNCODETYPE.DNCODETYPE_SAP);
            }
            if (errorMap.containsKey("E")) {
                //组装数据
                SpCreateInResultDataVo spCreateInResultDataVo = SpCreateInResultDataVo
                        .builder()
                        .successData(errorMap.get("successData"))
                        .errorData(errorMap.get("errorData"))
                        .build();
                log.info("TraceMdmQrCodeServiceImpl-spCreateIn spCreateInResultDataVo result :{} ", spCreateInResultDataVo);
              /*  String msg = "";
                if(!org.springframework.util.StringUtils.isEmpty(spCreateInResultDataVo.getSuccessData())){
                    msg = msg+"推送成功："+spCreateInResultDataVo.getSuccessData()+"。 \r\n";
                }
                if(!org.springframework.util.StringUtils.isEmpty(spCreateInResultDataVo.getErrorData())){
                    msg = msg+"推送失败："+spCreateInResultDataVo.getSuccessData()+"。 \r\n";
                }
                msg =msg + "请联系管理员。";*/
                return new ResponseResult<>(Constant.RESULT.FALSE, BusinessCode.CODE_1006, errorMap.get("E"), spCreateInResultDataVo);
                //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, errorMap.get("E"));
            }
        }

        List<String> barcodeList = qrList.stream().map(TraceMdmQrCode::getBeadBarcode).distinct().collect(Collectors.toList());
        //一个货单下如果数据类型是cdc_rdc_link不检验归属
        if (!qrList.get(0).getSource().equalsIgnoreCase(Constant.SOURCE.CDC_RDC_LINK) && !qrList.get(0).getSource().equalsIgnoreCase(Constant.SOURCE.SP_SHIP)) {
            TraceMdmQrCode traceMdmQrCode = qrList.get(0);
            if (!customerInfo.getCustCode().equalsIgnoreCase(traceMdmQrCode.getSpCode())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2042);
            }
            //判断参数条形码是否超过2100超过2100则拆分
            List<List<String>> averageList = averageList(barcodeList, 2000);
            List<TraceTrans> traceTransList1 = new ArrayList<>();
            for (List<String> list : averageList) {
                List<TraceTrans> traceTransListDB = this.getTraceTransList(list, null, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
                if (!CollectionUtils.isEmpty(traceTransListDB)) {
                    traceTransList1.addAll(traceTransListDB);
                }
            }
            //List<TraceTrans> traceTransList1 = this.getTraceTransList(barcodeList, null, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
            if (traceTransList1.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2050);
            }
            List<String> beadBarcodeList = traceTransList1.stream().map(TraceTrans::getBeadBarcode).collect(Collectors.toList());
            List<String> reduce = barcodeList.stream().filter(item -> !beadBarcodeList.contains(item)).collect(Collectors.toList());
            if (!reduce.isEmpty()) {
                log.info("spCreateIn 存在仓库未出库的条形码 数据为：{}", reduce);
                //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2053, reduce);
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2053, null);
            }
        }
        List<TraceTrans> traceTransList = new ArrayList();
        qrList.stream().forEach(x -> {
                    TraceTrans traceTrans = new TraceTrans();
                    traceTrans.setQrCode(x.getQrCode());
                    traceTrans.setSapCustno(userCustCode);
                    traceTrans.setCustType(Constant.USER_TYPE.SUER_SP);
                    traceTrans.setCustName(customerInfo.getCustName());
                    traceTrans.setTransType(Constant.TRANSTYPE.IN);
                    traceTrans.setTimeStamp(DateUtil.getDate());
                    traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
                    traceTrans.setCreatedTime(new Date());
                    traceTrans.setCreatedBy(name);
                    traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                    traceTrans.setCustomerGpsId(spCreateInTransDto.getCustomerGpsId());
                    traceTrans.setVersion(0);
                    traceTrans.setBeadBarcode(x.getBeadBarcode());
                    traceTrans.setGyDoNumber(spCreateInTransDto.getDnCode());
                    traceTrans.setSkuCode(x.getSkuCode());
                    traceTrans.setLinkType(Constant.LINKTYPE.DEFAULT);
                    traceTransList.add(traceTrans);
                }
        );
        //对比brCode是否入库
        //判断参数条形码是否超过2100超过2100则拆分
        List<List<String>> averageList = averageList(barcodeList, 2000);
        List<TraceTrans> traceTransListIn = new ArrayList<>();
        for (List<String> list : averageList) {
            List<TraceTrans> traceTransListDB = this.getTraceTransList(list, null, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
            if (!CollectionUtils.isEmpty(traceTransListDB)) {
                traceTransListIn.addAll(traceTransListDB);
            }
        }
        //List<TraceTrans> TraceTransList = this.getTraceTransList(barcodeList, null, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
        List<String> traceList = traceTransListIn.stream().map(TraceTrans::getBeadBarcode).distinct().collect(Collectors.toList());
        List<TraceTrans> fileTraceTransList = traceTransList.stream().filter(item -> !traceList.contains(item.getBeadBarcode())).collect(Collectors.toList());

        if (fileTraceTransList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2030);
        }
        //数据来源是cdc_rdc_link直接赋值当前入库SP信息
        if (qrList.get(0).getSource().equalsIgnoreCase(Constant.SOURCE.CDC_RDC_LINK)) {
            log.info("TraceMdmQrCodeServiceImpl-spCreateIn CDC_RDC_LINK qrList.get(0).getSource(): " + qrList.get(0).getSource());
            QueryWrapper updateQw = new QueryWrapper();
            TraceMdmQrCode qr = new TraceMdmQrCode();
            //20240930优化，解决服务商入库后，未更新入库服务商问题
            if (getCdcRdcLink(spCreateInTransDto.getDnCode())) {
                //波次单号
                updateQw.eq("grouping_qr_code", spCreateInTransDto.getDnCode());
            } else {
                //DO单号
                updateQw.eq("gy_do_number", spCreateInTransDto.getDnCode());
            }
            qr.setSpCode(userCustCode);
            qr.setSpName(custName);
            this.baseMapper.update(qr, updateQw);
        } else if (qrList.get(0).getSource().equalsIgnoreCase(Constant.SOURCE.SP_SHIP)) {
            log.info("TraceMdmQrCodeServiceImpl-spCreateIn SP_SHIP qrList.get(0).getSource(): " + qrList.get(0).getSource());
            QueryWrapper updateQw = new QueryWrapper();
            TraceMdmQrCode qr = new TraceMdmQrCode();
            if (getCdcRdcLink(spCreateInTransDto.getDnCode())) {
                //波次单号
                updateQw.eq("grouping_qr_code", spCreateInTransDto.getDnCode());
            } else {
                //DO单号
                updateQw.eq("gy_do_number", spCreateInTransDto.getDnCode());
            }
            qr.setSpCode(userCustCode);
            qr.setSpName(custName);
            this.baseMapper.update(qr, updateQw);
        }
        log.info("TraceMdmQrCodeServiceImpl-spCreateIn fileTraceTransList: " + fileTraceTransList.size());
        this.traceTransService.insertBatch(fileTraceTransList);
        // 线程异步保存tracetrans数据
       /* ExecutorService executor = Executors.newCachedThreadPool();
        executor.submit(() -> syncSaveTracetrans(fileTraceTransList));*/
        return new ResponseResult(null);
    }

    /**
     * 均分list
     *
     * @param listData
     * @param sheetMaxDataNum
     * @return
     */
    private List<List<String>> averageList(List<String> listData, int sheetMaxDataNum) {
        int sheetNum = 1;
        if ((!CollectionUtils.isEmpty(listData)) && listData.size() > sheetMaxDataNum) {
            int size = listData.size();
            int totalnum = size / sheetMaxDataNum;
            if (size % sheetMaxDataNum > 0) {
                totalnum++;
            }
            sheetNum = totalnum;
        }
        List<List<String>> subList = new ArrayList<>();
        for (int i = 0; i < sheetNum; i++) {
            int end = listData.size();
            if (((i + 1) * sheetMaxDataNum) > end) {
                subList.add(listData.subList((i * sheetMaxDataNum), end));
            } else {
                subList.add(listData.subList((i * sheetMaxDataNum), ((i + 1) * sheetMaxDataNum)));
            }
        }
        return subList;
    }

    /**
     * 异步保存经销商入库记录信息
     *
     * @param fileTraceTransList
     */
    public void syncSaveTracetrans(List<TraceTrans> fileTraceTransList) {
        Long start = System.currentTimeMillis();
        log.info("经销商入库保存的trancetrans数据的总量为：{}，开始时间为：{}", fileTraceTransList.size(), start);
        this.traceTransService.insertBatch(fileTraceTransList);
        Long end = System.currentTimeMillis();
        log.info("经销商入库保存的trancetrans数据的总量为：{}，结束时间为：{}", fileTraceTransList.size(), end);
    }

    public ResponseResult get47GynumberResponseResult(List<TraceMdmQrCode> qrList) {
        List<TraceMdmQrCode> qrcodeListOf47 = qrList.stream().filter(qrcode -> Objects.equals("47", qrcode.getGyDoNumber().trim().length() >= 2 ? qrcode.getGyDoNumber().substring(0, 2) : null)).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(qrcodeListOf47)) {
            Map<String, Long> gyNumberGroupCount = qrcodeListOf47.stream().collect(Collectors.groupingBy(qrcode -> qrcode.getGyDoNumber(), Collectors.counting()));
            Map<String, Long> skuCodeNumGroupCont = qrcodeListOf47.stream().collect(Collectors.groupingBy(qrcode -> qrcode.getSkuCode(), Collectors.counting()));
            for (Map.Entry<String, Long> entry : gyNumberGroupCount.entrySet()) {
                String key = entry.getKey();
                Long traceAbilitySkuNumAll = entry.getValue();
                //调用sap接口访问数据查看数据是否一致
                Long startTime = System.currentTimeMillis();
                log.info("=================getSapDnCodeList--------sap start Total " + startTime + " ms");
                Map<String, Object> todoInfo = new HashMap<>();
                todoInfo.put("SAP_DO_NO", key);
                todoInfo.put("GL", webServerGl);
                String makeXml = WebServerUtil.getMakeXml(todoInfo);
                log.info("=================getWebserver-------- 请求路径 webServerUrl " + webServerUrl);
                // log.info("=================getWebserver-------- 请求账号密码 " + "userName: " + webServerUserName + " passWord: " + webServerPassWord);
                JSONObject jsonBean = WebServerUtil.getWebserver(webServerUrl, webServerUserName, webServerPassWord, makeXml);
                log.info("=================TraceMdmQrCodeServiceImpl-spCreateIn -sap --------jsonBean 返回数据 " + jsonBean);
                log.info("=================TraceMdmQrCodeServiceImpl-spCreateIn -sap -------getWebserver 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
                if (!jsonBean.get("responseCode").equals(BusinessCode.CODE_200)) {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2031);
                }
                JSONObject cn = jsonBean.getJSONObject("MT_Delivery_Query_Response_RTM_CN");
                Object line = cn.get("Line");
                String shipto = String.valueOf(cn.get("SHIPTO"));
                JSONArray jsonArray = new JSONArray();
                if (line instanceof JSONArray) {
                    jsonArray = (JSONArray) line;
                } else {
                    JSONObject line1 = (JSONObject) line;
                    if (line1.get("SAP_MATERIAL").toString().equalsIgnoreCase("ERROR")) {
                        log.error("TraceMdmQrCodeServiceImpl-spCreateIn ERROR" + line1.get("SAP_DESC").toString());
                        return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2013);
                    }
                    jsonArray.add(line1);
                }
                if (jsonArray.isEmpty()) {
                    log.error("TraceMdmQrCodeServiceImpl-spCreateIn jsonArray is null");
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2013);
                }
                //校验sap中的产品数量如果不一致，则提示
                if (traceAbilitySkuNumAll != jsonArray.size()) {
                    log.error("TraceMdmQrCodeServiceImpl-spCreateIn jsonArray is not equal traceAbilitySkuNumAll:{},jsonArray.size{}", traceAbilitySkuNumAll, jsonArray.size());
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2013);
                }
                List<GetSapDnCodeListVo> errorData = new ArrayList<>();
                jsonArray.forEach(js -> {
                    GetSapDnCodeListVo getSapDnCodeListVo = new GetSapDnCodeListVo();
                    JSONObject js1 = (JSONObject) js;
                    String sap_material = js1.get("SAP_MATERIAL").toString();
                    //sku名称
                    getSapDnCodeListVo.setSkuName(js1.get("SAP_DESC").toString());
                    //sku总数量
                    String str = js1.get("QTY").toString();
                    String skuNum = str.substring(0, str.indexOf("."));
                    //skuCode
                    getSapDnCodeListVo.setSkuCode(sap_material);
                    //sku当前数量
                    getSapDnCodeListVo.setSkuNums("");
                    // 校验skucode 是否一致不一致提示
                    if (!skuCodeNumGroupCont.containsKey(sap_material)) {
                        log.error("TraceMdmQrCodeServiceImpl-spCreateIn jsonArray  not contain sap_material {}", sap_material);
                        errorData.add(getSapDnCodeListVo);
                    }
                    /*//校验数量是否一致
                    if(skuCodeNumGroupCont.get(sap_material) != Long.valueOf(skuNum)){
                        log.error("TraceMdmQrCodeServiceImpl-spCreateIn jsonArray is not equal traceAbilitySkuNumAll:{},jsonArray.size{}",traceAbilitySkuNumAll,jsonArray.size());
                        errorData.add(getSapDnCodeListVo);
                    }*/
                });
                //判断错误信息
                if (!CollectionUtils.isEmpty(errorData)) {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2031, errorData);
                }
            }
        }
        return null;
    }

    @Override
    @Transactional
    public ResponseResult spCreateOut(SpCreateOutTransDto spCreateOutTransDto, String createType) throws Exception {
        log.info("TraceMdmQrCodeServiceImpl-spCreateOut 请求： " + spCreateOutTransDto);
        if (spCreateOutTransDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String custName = infoBean.getCustName();
        String name = UserUtil.getUserData().getUser().getCode();
        List<String> qrCodeList = new ArrayList<>();
        Map<String, String> skuCodeMap = new HashMap();
        //查看二维码是否重复
        ResponseResult filterByQrCode = this.getFilterByQrCode(spCreateOutTransDto.getList());
        if (!filterByQrCode.isResult()) {
            return filterByQrCode;
        }
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.SUER_SP, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //扫码枪校验仓库是否属于当前登录人(并获取仓库名称)
        String factoryName = null;
        if (Constant.LOCATION.LOCATION_YES.equals(createType)) {
            //查询仓库id是否属于当前登录人
            ResponseResult gpsBean = this.getGpsBean(spCreateOutTransDto.getCustomerGpsId(), customerInfo.getId());
            if (!gpsBean.isResult()) {
                return gpsBean;
            }
            //查询仓库名称
            BaseCustomerGps baseCustomerGps = (BaseCustomerGps) gpsBean.getData();
            if (baseCustomerGps != null) {
                factoryName = baseCustomerGps.getFactoryName();
            }
        }

        Map<String, String> map = new HashMap<>();
        spCreateOutTransDto.getList().stream().forEach(x -> {
            map.put(x, "");
        });
        //ResponseResult checkInAndOutByList = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES,Constant.TRANSTYPE.OUT);
        //更改新的校验
        ResponseResult checkInAndOutByList = this.checkInAndOutService.getCheckInAndOutByListBySp(map, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES, Constant.TRANSTYPE.OUT);
        if (!checkInAndOutByList.isResult()) {
            return checkInAndOutByList;
        }
        List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOutByList.getData();
        checkInAndOutVoList.forEach(x -> {
            qrCodeList.add(x.getQrCode());
            skuCodeMap.put(x.getQrCode(), x.getSkuCode());
        });
        //二维码list
        if (qrCodeList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2028);
        }
        //对比qrCode是否出库
        List<TraceTrans> TraceTransList = this.getTraceTransListByQrCode(qrCodeList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
        if (!TraceTransList.isEmpty()) {
            List<String> traceList = TraceTransList.stream().map(TraceTrans::getQrCode).distinct().collect(Collectors.toList());
            List<String> reduce = qrCodeList.stream().filter(item -> traceList.contains(item)).collect(Collectors.toList());
            if (!reduce.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041, reduce);
            }
        }
        //对比qrCode是否有入库记录
        List<TraceTrans> TraceTransInList = this.getTraceTransListByQrCode(qrCodeList, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
        if (TraceTransInList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2036);
        }
        List<String> traceList = TraceTransInList.stream().map(TraceTrans::getQrCode).distinct().collect(Collectors.toList());
        List<String> reduce = qrCodeList.stream().filter(item -> !traceList.contains(item)).collect(Collectors.toList());
        if (!reduce.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2036, reduce);
        }
        //查看主数据是否存在当前qrCode
        QueryWrapper TraceMdmQrCodeQueryWrapper1 = new QueryWrapper();
        TraceMdmQrCodeQueryWrapper1.in("qr_code", qrCodeList);
        List<TraceMdmQrCode> qrCodeLists = this.list(TraceMdmQrCodeQueryWrapper1);
        if (qrCodeLists.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2028);
        }
        //判断查询的数量是否和表的数据一致 不一致提示出不存在的qrCode
        List<String> qrList = qrCodeLists.stream().map(TraceMdmQrCode::getQrCode).distinct().collect(Collectors.toList());
        List<String> qrError = qrCodeList.stream().filter(item -> !qrList.contains(item)).collect(Collectors.toList());
        if (!qrError.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2028, qrError);
        }
        //取出货单号  key是qrCode  value是对应货单
        Map<String, String> dnMap = qrCodeLists.stream().collect(Collectors.toMap(m -> m.getQrCode(), m -> m.getGyDoNumber()));
        //把TraceMdmQrCode表list集合转为map key为二维码  value为条形码
        Map<String, String> traceMdmQrCodeMap = qrCodeLists.stream().collect(Collectors.toMap(x -> x.getQrCode(), x -> x.getBeadBarcode()));
        //把不属于当前登录人的qrCode筛选出来
        List<String> qrUpdate = qrCodeLists.stream().filter(item -> !customerInfo.getCustCode().equals(item.getSpCode())).map(qr -> qr.getQrCode()).collect(Collectors.toList());
        //主数据表中数据不属于当前登录人更新为当前登录人
        if (!qrUpdate.isEmpty()) {
            QueryWrapper updateQueryWrapper = new QueryWrapper();
            TraceMdmQrCode bean_ = new TraceMdmQrCode();
            bean_.setSpCode(userCustCode);
            bean_.setSpName(custName);
            bean_.setCollusionFlag(Constant.COLLUSIONFLAG.COLLUSIONFLAGYES);
            updateQueryWrapper.in("qr_code", qrUpdate);
            this.baseMapper.update(bean_, updateQueryWrapper);
        }
        List<TraceTrans> traceTransList = new ArrayList();
        final String spFactoryName = factoryName;
        qrCodeList.forEach(x -> {
            TraceTrans traceTrans = new TraceTrans();
            traceTrans.setQrCode(x);
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setCustType(Constant.USER_TYPE.SUER_SP);
            traceTrans.setCustName(customerInfo.getCustName());
            traceTrans.setTransType(Constant.TRANSTYPE.OUT);
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCreatedBy(name);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTrans.setVersion(0);
            traceTrans.setBeadBarcode(traceMdmQrCodeMap.get(x));
            traceTrans.setGyDoNumber(dnMap.get(x));
            traceTrans.setSkuCode(skuCodeMap.get(x));
            traceTrans.setLinkType(Constant.LINKTYPE.DEFAULT);
            traceTrans.setOrderNo(spCreateOutTransDto.getOrderNo());

            //服务商扫描出库增强，扫描出库仓库ID和仓库名称取 出库缓存数据中的仓库ID和仓库名称
            List<TraceTrans> transList = this.getTraceTransListByQrCode(x, Constant.TRANSTYPE.DRAFT, Constant.USER_TYPE.SUER_SP, userCustCode);
            log.info("==####服务商扫描出库数据保存，qrCode:{},userCustCode:{}，缓存transList:{}",x,userCustCode,JsonUtil.toJSONString(transList));
            if(CollectionUtils.isEmpty(transList)){
                traceTrans.setCustomerGpsFactoryName(spFactoryName);
                traceTrans.setCustomerGpsId(spCreateOutTransDto.getCustomerGpsId());
            }else{
                traceTrans.setCustomerGpsFactoryName(transList.get(0).getCustomerGpsFactoryName());
                traceTrans.setCustomerGpsId(transList.get(0).getCustomerGpsId());
            }

            traceTransList.add(traceTrans);
        });
        if (traceTransList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.MES_FAIL);
        }
        List<TraceTrans> traceTransListByQrCode = this.getTraceTransListByQrCode(qrList, null, null);
        if (!traceTransListByQrCode.isEmpty()) {
            //该查询记录包含已经退单的数据，需将退单的数据删除
            List<TraceTrans> returnList = traceTransListByQrCode.stream().filter(traceTrans -> (Constant.TRANSTYPE.RETURN.equalsIgnoreCase(traceTrans.getTransType()) || Constant.TRANSTYPE.RETURN_DRAFT.equalsIgnoreCase(traceTrans.getTransType()))).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(returnList)) {
                List<Integer> transIdList = returnList.stream().map(TraceTrans::getTransId).collect(Collectors.toList());
                //删除退单的记录
                traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery().in(TraceTrans::getTransId, transIdList));
            }
            traceTransListByQrCode.forEach(x -> x.setOrderNo(spCreateOutTransDto.getOrderNo()));
            this.traceTransService.updateBatchById(traceTransListByQrCode);
        }
        this.traceTransService.insertBatch(traceTransList);
        //把所有入库的qr码订单状态都修改为未取消
        traceTransList.forEach(x -> {
            QueryWrapper qrQueryWrapper = new QueryWrapper();
            TraceMdmQrCode qrBean = new TraceMdmQrCode();
            qrQueryWrapper.eq("qr_code", x.getQrCode());
            qrBean.setOrderStatus(Constant.ORDERStATUS.TRUE);
            this.traceMdmQrCodeMapper.update(qrBean, qrQueryWrapper);
        });
        QueryWrapper orderNoRecordNeanQueryWrapper = new QueryWrapper();
        orderNoRecordNeanQueryWrapper.eq("order_no", spCreateOutTransDto.getOrderNo());
        orderNoRecordNeanQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_TWO);
        OrderNoRecord one = orderNoRecordService.getOne(orderNoRecordNeanQueryWrapper);
        if (!Objects.isNull(one)) {
            orderNoRecordService.removeById(one.getId());
        }

        //Normal订单 服务商出库完成，服务商扫码出库时间需要实时同步RTM
        //20240729逻辑修改 服务商提交部分扫码或者全部扫描数据后，都推RTM服务商扫码出库时间
        String orderNo = spCreateOutTransDto.getOrderNo();
        log.info("==####服务商扫码出库完成，订单号:{}，对于Normal订单需要将发货时间同步给RTM!",orderNo);
        if(StringUtils.isNotBlank(orderNo) && orderNo.trim().substring(0, 1).equalsIgnoreCase("W")){
            OrderStatusForm orderStatusForm = new OrderStatusForm();
            orderStatusForm.setChannel(1);
            orderStatusForm.setOrderNo(Arrays.asList(orderNo));
            orderStatusForm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
            orderStatusForm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
            orderStatusForm.setSubmitShipGoodsDate(getcurrentDateStr());
            spScanNormalOrderSyncRtm(orderStatusForm);
        }

        //当前订单下所有sku都出完后记录
        if (Constant.ORDERNORECORDFLAG.SAPFLAG_YES.equals(spCreateOutTransDto.getCompleteFlag())) {

            //20240731优化，增加校验，客户端传出库完成标识的同时，后台需要校验轮胎的出库条数是否等于订单的轮胎条数（一个订单存在出库多个发货单）
            List<TraceRtmOrderTimeRecord> timeRecordList = traceRtmOrderTimeRecordService.list(Wrappers.<TraceRtmOrderTimeRecord>lambdaQuery().eq(TraceRtmOrderTimeRecord::getOrderCode, orderNo));
            if(!CollectionUtils.isEmpty(timeRecordList)){
                String quantity = timeRecordList.get(0).getQuantity();
                int transOutCount = this.getTraceTransCount(orderNo, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
                log.info("==####服务商出库优化，增加校验，客户端传出库完成标识的同时，后台需要校验轮胎的出库条数是否等于订单的轮胎总条数（一个订单存在出库多个发货单），quantity:{},transOutCount:{}",quantity,transOutCount);
                if(quantity.equals(ObjectUtils.toString(transOutCount))){
                    QueryWrapper noRecordQueryWrapper = new QueryWrapper();
                    noRecordQueryWrapper.eq("order_no", spCreateOutTransDto.getOrderNo());
                    noRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
                    if (orderNoRecordService.count(noRecordQueryWrapper) <= 0) {
                        OrderNoRecord orderNoRecord = new OrderNoRecord();
                        orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SIX);
                        orderNoRecord.setOrderNo(spCreateOutTransDto.getOrderNo());
                        //添加扫码完成记录
                        orderNoRecordService.save(orderNoRecord);
                    }
                }

            }else{
                //TraceRtmOrderTimeRecord记录为空则走原来的逻辑
                log.info("TraceMdmQrCodeServiceImpl-spCreateOut 订单完成开始记录 ： " + spCreateOutTransDto.getCompleteFlag());
                QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
                orderNoRecordQueryWrapper.eq("order_no", spCreateOutTransDto.getOrderNo());
                orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
                if (orderNoRecordService.count(orderNoRecordQueryWrapper) <= 0) {
                    OrderNoRecord orderNoRecord = new OrderNoRecord();
                    orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SIX);
                    orderNoRecord.setOrderNo(spCreateOutTransDto.getOrderNo());
                    orderNoRecordService.save(orderNoRecord);

                }
            }

        } //订单来源判断订单来源，天猫订单只要出库一次既是同步状态出库状态
        sendSporderNooutStatue(spCreateOutTransDto, 1);
        //确定后删除缓存数据
        log.info("sp出库删除缓存传入的参数为2：{}，{}", qrCodeList, spCreateOutTransDto.getOrderNo());
        traceTransMapper.delete(Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP)
                .in(TraceTrans::getQrCode, qrCodeList)
                .eq(TraceTrans::getOrderNo, spCreateOutTransDto.getOrderNo()));

        String userName = UserUtil.getUserData().getUser().getName();
        ExecutorService executor = Executors.newCachedThreadPool();
        executor.submit(() -> saveOrderScan(spCreateOutTransDto.getOrderNo(), userName));
        return new ResponseResult(null);
    }

    /**
     * sp出库则同步出库状态
     *
     * @param spCreateOutTransDto , operationType 1:全部订单；2天猫订单
     */
    void sendSporderNooutStatue(SpCreateOutTransDto spCreateOutTransDto, int operationType) {
        if (operationType == 1) {
            log.info("sp出库全部同步出库状态：{}", spCreateOutTransDto.getOrderNo());
            OrderStatusForm rtmtoparm2 = new OrderStatusForm();
            rtmtoparm2.setChannel(1);
            rtmtoparm2.setOrderNo(Arrays.asList(spCreateOutTransDto.getOrderNo()));
            rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
            rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.tm_shipped);
            rtmtoparm2.setSubmitShipGoodsDate(getcurrentDateStr());
            tailInteractiveService.toRtm(rtmtoparm2);
        } else {
            ResponseResult responseResult = checkOrderSource(spCreateOutTransDto.getOrderNo(), 3);
            if (responseResult.getCode() == BusinessCode.CODE_OK) {
                OrderStatusForm rtmtoparm2 = new OrderStatusForm();
                rtmtoparm2.setChannel(1);
                rtmtoparm2.setOrderNo(Arrays.asList(spCreateOutTransDto.getOrderNo()));
                rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
                rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.tm_shipped);
                rtmtoparm2.setSubmitShipGoodsDate(getcurrentDateStr());
                tailInteractiveService.toRtm(rtmtoparm2);
            } else {
                log.info("sp出库不是天猫订单：{}", responseResult);
            }
        }

    }


    @Override
    @Transactional
    public ResponseResult spCreateOutNew(SpCreateOutTransDto spCreateOutTransDto, String createType) throws Exception {
        log.info("TraceMdmQrCodeServiceImpl-spCreateOut 请求： " + spCreateOutTransDto);
        if (spCreateOutTransDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String custName = infoBean.getCustName();
        String name = UserUtil.getUserData().getUser().getCode();
        List<String> qrCodeList = new ArrayList<>();
        Map<String, String> skuCodeMap = new HashMap();
        //查看二维码是否重复
        ResponseResult filterByQrCode = this.getFilterByQrCode(spCreateOutTransDto.getList());
        if (!filterByQrCode.isResult()) {
            return filterByQrCode;
        }
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.SUER_SP, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //扫码枪校验仓库是否属于当前登录人
        if (Constant.LOCATION.LOCATION_YES.equals(createType)) {
            //查询仓库id是否属于当前登录人
            ResponseResult gpsBean = this.getGpsBean(spCreateOutTransDto.getCustomerGpsId(), customerInfo.getId());
            if (!gpsBean.isResult()) {
                return gpsBean;
            }
        }
        Map<String, String> map = new HashMap<>();
        spCreateOutTransDto.getList().stream().forEach(x -> {
            map.put(x, "");
        });
        ResponseResult checkInAndOutByList = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES, Constant.TRANSTYPE.OUT);
        if (!checkInAndOutByList.isResult()) {
            return checkInAndOutByList;
        }
        List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOutByList.getData();
        checkInAndOutVoList.forEach(x -> {
            qrCodeList.add(x.getQrCode());
            skuCodeMap.put(x.getQrCode(), x.getSkuCode());
        });
        //二维码list
        if (qrCodeList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2028);
        }
        //查看主数据是否存在当前qrCode
        QueryWrapper<TraceMdmQrCode> traceMdmQrCodeQueryWrapper1 = new QueryWrapper<>();
        traceMdmQrCodeQueryWrapper1.in("qr_code", qrCodeList);
        List<TraceMdmQrCode> qrCodeLists = this.list(traceMdmQrCodeQueryWrapper1);
        if (qrCodeLists.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2028);
        }
        //判断查询的数量是否和表的数据一致 不一致提示出不存在的qrCode
        List<String> qrList = qrCodeLists.stream().map(TraceMdmQrCode::getQrCode).distinct().collect(Collectors.toList());
        List<String> qrError = qrCodeList.stream().filter(item -> !qrList.contains(item)).collect(Collectors.toList());
        if (!qrError.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2028, qrError);
        }
        //查询qrcode中的发货单，以第一个为准即可，根据发货单校验出入货信息
        List<TraceMdmQrCode> codeList = this.list(Wrappers.<TraceMdmQrCode>lambdaQuery().eq(TraceMdmQrCode::getQrCode, qrCodeList.get(0)).orderByDesc(Base::getId));
        String gyDoNumber = codeList.get(0).getGyDoNumber();
        Assert.isTrue(StringUtils.isNotBlank(gyDoNumber), "(gyDoNumber出货单号不能为空)");
        // why： 由于可以进行二次出入库因此验出库记录信息(关联出货单号)
        //对比qrCode是否出库
        List<TraceTrans> TraceTransList = this.getTraceTransListByQrCodeNew(qrCodeList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP, gyDoNumber);
        if (!TraceTransList.isEmpty()) {
            List<String> traceList = TraceTransList.stream().map(TraceTrans::getQrCode).distinct().collect(Collectors.toList());
            List<String> reduce = qrCodeList.stream().filter(item -> traceList.contains(item)).collect(Collectors.toList());
            if (!reduce.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2041, reduce);
            }
        }
        //对比qrCode是否有入库记录
        List<TraceTrans> traceTransInList = this.getTraceTransListByQrCodeNew(qrCodeList, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP, gyDoNumber);
        if (traceTransInList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2036);
        }
        List<String> traceList = traceTransInList.stream().map(TraceTrans::getQrCode).distinct().collect(Collectors.toList());
        List<String> reduce = qrCodeList.stream().filter(item -> !traceList.contains(item)).collect(Collectors.toList());
        if (!reduce.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2036, reduce);
        }
        //取出货单号  key是qrCode  value是对应货单
        Map<String, String> dnMap = qrCodeLists.stream().collect(Collectors.toMap(m -> m.getQrCode(), m -> m.getGyDoNumber()));
        //把TraceMdmQrCode表list集合转为map key为二维码  value为条形码
        Map<String, String> traceMdmQrCodeMap = qrCodeLists.stream().collect(Collectors.toMap(x -> x.getQrCode(), x -> x.getBeadBarcode()));
        //把不属于当前登录人的qrCode筛选出来
        List<String> qrUpdate = qrCodeLists.stream().filter(item -> !customerInfo.getCustCode().equals(item.getSpCode())).map(qr -> qr.getQrCode()).collect(Collectors.toList());
        //主数据表中数据不属于当前登录人更新为当前登录人
        if (!qrUpdate.isEmpty()) {
            QueryWrapper<TraceMdmQrCode> updateQueryWrapper = new QueryWrapper<>();
            TraceMdmQrCode bean_ = new TraceMdmQrCode();
            bean_.setSpCode(userCustCode);
            bean_.setSpName(custName);
            bean_.setCollusionFlag(Constant.COLLUSIONFLAG.COLLUSIONFLAGYES);
            updateQueryWrapper.in("qr_code", qrUpdate);
            this.baseMapper.update(bean_, updateQueryWrapper);
        }
        List<TraceTrans> traceTransList = new ArrayList<>();
        qrCodeList.forEach(x -> {
            TraceTrans traceTrans = new TraceTrans();
            traceTrans.setQrCode(x);
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setCustType(Constant.USER_TYPE.SUER_SP);
            traceTrans.setCustName(customerInfo.getCustName());
            traceTrans.setTransType(Constant.TRANSTYPE.OUT);
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCreatedBy(name);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTrans.setVersion(0);
            traceTrans.setBeadBarcode(traceMdmQrCodeMap.get(x));
            traceTrans.setCustomerGpsId(spCreateOutTransDto.getCustomerGpsId());
            traceTrans.setGyDoNumber(dnMap.get(x));
            traceTrans.setSkuCode(skuCodeMap.get(x));
            traceTrans.setLinkType(Constant.LINKTYPE.DEFAULT);
            traceTrans.setOrderNo(spCreateOutTransDto.getOrderNo());
            traceTransList.add(traceTrans);
        });
        if (traceTransList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.MES_FAIL);
        }
        List<TraceTrans> traceTransListByQrCode = this.getTraceTransListByQrCodeNew(qrList, null, null, gyDoNumber);
        if (!traceTransListByQrCode.isEmpty()) {
            traceTransListByQrCode.forEach(x -> x.setOrderNo(spCreateOutTransDto.getOrderNo()));
            this.traceTransService.updateBatchById(traceTransListByQrCode);
        }
        this.traceTransService.insertBatch(traceTransList);
        //把所有入库的qr码订单状态都修改为未取消
        traceTransList.forEach(x -> {
            QueryWrapper<TraceMdmQrCode> qrQueryWrapper = new QueryWrapper<>();
            TraceMdmQrCode qrBean = new TraceMdmQrCode();
            qrQueryWrapper.eq("qr_code", x.getQrCode());
            qrQueryWrapper.eq("gy_do_number", gyDoNumber);
            qrBean.setOrderStatus(Constant.ORDERStATUS.TRUE);
            this.traceMdmQrCodeMapper.update(qrBean, qrQueryWrapper);
        });
        QueryWrapper orderNoRecordNeanQueryWrapper = new QueryWrapper();
        orderNoRecordNeanQueryWrapper.eq("order_no", spCreateOutTransDto.getOrderNo());
        orderNoRecordNeanQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_TWO);
        OrderNoRecord one = orderNoRecordService.getOne(orderNoRecordNeanQueryWrapper);
        if (!Objects.isNull(one)) {
            orderNoRecordService.removeById(one.getId());
        }
        //当前订单下所有sku都出完后记录
        if (Constant.ORDERNORECORDFLAG.SAPFLAG_YES.equals(spCreateOutTransDto.getCompleteFlag())) {
            log.info("TraceMdmQrCodeServiceImpl-spCreateOut 订单完成开始记录 ： " + spCreateOutTransDto.getCompleteFlag());
            QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
            orderNoRecordQueryWrapper.eq("order_no", spCreateOutTransDto.getOrderNo());
            orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
            if (orderNoRecordService.count(orderNoRecordQueryWrapper) <= 0) {
                OrderNoRecord orderNoRecord = new OrderNoRecord();
                orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SIX);
                orderNoRecord.setOrderNo(spCreateOutTransDto.getOrderNo());
                orderNoRecordService.save(orderNoRecord);
            }
        }
        String userName = UserUtil.getUserData().getUser().getName();
        ExecutorService executor = Executors.newCachedThreadPool();
        executor.submit(() -> saveOrderScan(spCreateOutTransDto.getOrderNo(), userName));
        return new ResponseResult(null);
    }


    public void saveOrderScan(String orderNo, String userName) {
        Assert.isTrue(StringUtils.isNoneBlank(orderNo), "订单编号不能为空");
        CrmWsOrderScanDto crmWsOrderScanDto = new CrmWsOrderScanDto();
        QueryWrapper<TraceTrans> qw = new QueryWrapper<>();
        qw.eq("order_no", orderNo);
        qw.eq("cust_type", Constant.USER_TYPE.SUER_SP);
        qw.eq("trans_type", Constant.TRANSTYPE.OUT);
        Integer count = traceTransMapper.selectCount(qw);
        crmWsOrderScanDto.setOrderNo(orderNo);
        crmWsOrderScanDto.setScanNum(count);
        crmWsOrderScanDto.setCreated(new Date());
        crmWsOrderScanDto.setUpdated(new Date());
        if (StringUtils.isNotBlank(userName)) {
            crmWsOrderScanDto.setCreatedBy(userName);
            crmWsOrderScanDto.setUpdatedBy(userName);
        }
        log.info("根据订单编号更新扫码数量");
        log.info("入参crmWsOrderScanDto = " + crmWsOrderScanDto.toString());
        Assert.notNull(crmWsOrderScanDto, "参数不能为空！");
        Assert.isTrue(StringUtils.isNoneBlank(crmWsOrderScanDto.getOrderNo()), "订单编号不能为空");
        Assert.notNull(crmWsOrderScanDto.getScanNum(), "扫码数量不能为空");
        JSONObject json = new JSONObject();
        json.put("orderNo", crmWsOrderScanDto.getOrderNo());
        json.put("scanNum", crmWsOrderScanDto.getScanNum());
        if (StringUtils.isNotBlank(crmWsOrderScanDto.getCreatedBy())) {
            json.put("createdBy", crmWsOrderScanDto.getCreatedBy());
        }
        if (StringUtils.isNotBlank(crmWsOrderScanDto.getUpdatedBy())) {
            json.put("updatedBy", crmWsOrderScanDto.getUpdatedBy());
        }
        json.put("updated", crmWsOrderScanDto.getUpdated());
        json.put("created", crmWsOrderScanDto.getCreated());
        JSONObject jsonObject = null;
        try {
            jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12685/v1/saveOrderScan", json.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        log.info("-----------=========jsonObject = " + jsonObject.toString());
    }


    @Override
    @Transactional
    public ResponseResult getSpReplace(GetSpReplaceDto getSpReplaceDto) throws Exception {
        log.info("TraceMdmQrCodeServiceImpl-getSpReplace 请求： " + getSpReplaceDto);
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        Map<String, String> barcodeMap = new HashMap<>();
        //校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.getFilter(getSpReplaceDto.getList());
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //校验当前登录人身份
//        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode,Constant.USER_TYPE.SUER_SP, null);
//        if (!customerInfoResponse.isResult()) {
//            return customerInfoResponse;
//        }
//        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        Map<String, String> map = new HashMap<>();
        getSpReplaceDto.getList().stream().forEach(x -> {
            map.put(x.getQrCode(), x.getBarCode());
        });
        ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.YES, Constant.COMPLETEFLAG.COMPLETEFLAGNO, Constant.TRANSTYPE.REPLACE);
        if (!checkInAndOut1.isResult()) {
            return checkInAndOut1;
        }
        List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
        checkInAndOutVoList.forEach(x -> {
            barcodeMap.put(x.getBarCode(), x.getQrCode());
        });
        //条形码二维码map
        if (barcodeMap.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
        }
        //查询当前brCode是否存在
        List<String> brList_ = barcodeMap.entrySet().stream().map(br -> br.getKey()).distinct().collect(Collectors.toList());
        QueryWrapper TraceMdmQrCodeQueryWrapper = new QueryWrapper();
        TraceMdmQrCodeQueryWrapper.in("bead_barcode", brList_);
        List<TraceMdmQrCode> barCodeList = this.list(TraceMdmQrCodeQueryWrapper);
        if (barCodeList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
        }
        //批量查询当前qrCode是否存在存在不可替换
        List<String> qrList_ = barcodeMap.entrySet().stream().map(qr -> qr.getValue()).distinct().collect(Collectors.toList());
        QueryWrapper TraceMdmQrCodeQueryWrapper1 = new QueryWrapper();
        TraceMdmQrCodeQueryWrapper1.in("qr_code", qrList_);
        List<TraceMdmQrCode> qrCodeList = this.list(TraceMdmQrCodeQueryWrapper1);
        if (!qrCodeList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2015);
        }
        //查询当前替换信息是否属于当前登录人
        //一个货单下如果数据类型是cdc_rdc_link不检验归属
        if (!Constant.SOURCE.CDC_RDC_LINK.equals(barCodeList.get(0).getSource()) && Constant.USER_TYPE.SUER_SP.equals(infoBean.getCustType())) {
            if (!infoBean.getCustCode().equalsIgnoreCase(barCodeList.get(0).getSpCode())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2026);
            }
        }
        List<TraceMdmQrCode> barCodeupdateList = new ArrayList<>();
        List<TraceMdmQrCodeRecord> traceMdmQrCodeRecord = new ArrayList<>();
        barCodeList.forEach(x -> {
            TraceMdmQrCode qrbean = new TraceMdmQrCode();
            qrbean.setReplacementQrCode(x.getQrCode());
            qrbean.setQrCode(barcodeMap.get(x.getBeadBarcode()));
            qrbean.setId(x.getId());
            barCodeupdateList.add(qrbean);
            TraceMdmQrCodeRecord qrRecordBean = new TraceMdmQrCodeRecord();
            BeanCopier copier = BeanCopier.create(TraceMdmQrCode.class, TraceMdmQrCodeRecord.class, false);
            copier.copy(x, qrRecordBean, null);
            traceMdmQrCodeRecord.add(qrRecordBean);
        });
        //修改trace_mdm_qr_code表
        this.updateBatchById(barCodeupdateList);
        //修改trace_trans表
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.in("bead_barcode", brList_);
        List<TraceTrans> traceTransList = this.traceTransService.list(traceTransQueryWrapper);
        if (!traceTransList.isEmpty()) {
            traceTransList.forEach(x -> x.setQrCode(barcodeMap.get(x.getBeadBarcode())));
            this.traceTransService.updateBatchById(traceTransList);
        }
        //添加记录
        this.traceMdmQrCodeRecordService.insertBatch(traceMdmQrCodeRecord);
        return new ResponseResult();
    }


    @Override
    public ResponseResult getDnCodeList(GetDnCodeListDto getDnCodeListDto) throws JsonProcessingException {
        log.info("TraceMdmQrCodeServiceImpl-getDnCodeList 请求： " + getDnCodeListDto);
        Map<String, Object> ResponseMap = new HashMap();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String source = Constant.SOURCE.WAREHOUSE_LINK;
        if (getCdcRdcLink(getDnCodeListDto.getDnCode())) {
            //中外运查询
            source = Constant.SOURCE.CDC_RDC_LINK;
        }
        QueryWrapper qrWrapper = new QueryWrapper();
        qrWrapper.eq("gy_do_number", getDnCodeListDto.getDnCode());
        List<TraceMdmQrCode> list = this.baseMapper.selectList(qrWrapper);
        if (!list.isEmpty()) {
            TraceMdmQrCode traceMdmQrCode = list.get(0);
            log.error("TraceMdmQrCodeServiceImpl-getDnCodeList source : " + traceMdmQrCode.getSource());
            if (Constant.SOURCE.SP_SHIP.equals(traceMdmQrCode.getSource())) {
                source = Constant.SOURCE.SP_SHIP;
            }
        }
        List<GetDnCodeVo> dnCodeList = this.baseMapper.getDnCodeList(getDnCodeListDto, userCustCode, source);
        if (dnCodeList.isEmpty()) {
            log.error("TraceMdmQrCodeServiceImpl-getDnCodeList getDnCodeVoPageInfo is null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2013);
        }
        int sum = 0;
        for (GetDnCodeVo dncode : dnCodeList) {
            sum = sum + Integer.valueOf(dncode.getSkuNum());
        }
        ResponseMap.put("list", dnCodeList);
        ResponseMap.put("sum", sum);
        return new ResponseResult(ResponseMap);
    }

    @Override
    public ResponseResult getCdcInDnCodeList(GetDnCodeListDto getDnCodeListDto) throws JsonProcessingException {
        log.info("TraceMdmQrCodeServiceImpl-getCdcInDnCodeList 请求： " + getDnCodeListDto);
        Map<String, Object> ResponseMap = new HashMap<>();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String userCustName = infoBean.getCustName();
        String source = Constant.SOURCE.WAREHOUSE_LINK;
        /*if (getCdcRdcLink(getDnCodeListDto.getDnCode())) {
            //中外运查询
            source = Constant.SOURCE.CDC_RDC_LINK;
        }*/
       /* //校验当前登录人
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.USER_CDC, userCustName);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(getBindingTransDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }*/
        log.info("用户的userCustCode为：{}", userCustCode);
        QueryWrapper<TraceMdmQrCode> qrWrapper = new QueryWrapper<>();
        qrWrapper.eq("gy_do_number", getDnCodeListDto.getDnCode());
        List<TraceMdmQrCode> list = this.baseMapper.selectList(qrWrapper);
        if (!list.isEmpty()) {
            TraceMdmQrCode traceMdmQrCode = list.get(0);
            log.info("TraceMdmQrCodeServiceImpl-getCdcInDnCodeList source : " + traceMdmQrCode.getSource());
            if (!Constant.SOURCE.WAREHOUSE_LINK.equals(traceMdmQrCode.getSource())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2113);
            }
        }
        //判断出入库记录信息
        List<TraceTrans> traceTransList = traceTransService.list(Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getGyDoNumber, getDnCodeListDto.getDnCode())
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.SPOUT)
                .eq(TraceTrans::getSapCustno, userCustCode));
        if (CollectionUtils.isEmpty(traceTransList)) {
            log.info("TraceMdmQrCodeServiceImpl-getCdcInDnCodeList traceTransList is empty : ");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2113);
        }
        List<GetDnCodeVo> dnCodeList = this.baseMapper.getDnCodeList(getDnCodeListDto, userCustCode, source);
        if (dnCodeList.isEmpty()) {
            log.error("TraceMdmQrCodeServiceImpl-getCdcInDnCodeList getDnCodeVoPageInfo is null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2113);
        }
        int sum = 0;
        for (GetDnCodeVo dncode : dnCodeList) {
            sum = sum + Integer.valueOf(dncode.getSkuNum());
        }
        ResponseMap.put("list", dnCodeList);
        ResponseMap.put("sum", sum);
        return new ResponseResult(ResponseMap);
    }

    @Override
    @DnScanListAspect
    public ResponseResult getSapDnCodeList(GetDnCodeListDto getDnCodeListDto) {
        log.info("TraceMdmQrCodeServiceImpl-getSapDnCodeList 请求： " + getDnCodeListDto);

        //删转库单，根据发货单号获取列表，新增入参正则校验，传入的发货单号只能是数字格式（防止请求SAP时SAP解析异常）
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(getDnCodeListDto.getDnCode());
        if(StringUtils.isBlank(getDnCodeListDto.getDnCode()) || !matcher.matches()){
            log.info("==####仓库出库，根据发货单号获取列表，您输入的发货单号格式不正确，请重新输入！doNumber:{}",getDnCodeListDto.getDnCode());
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2133);
        }

        Map<String, Object> ResponseMap = new HashMap();
        long startTime = System.currentTimeMillis();
        List<GetSapDnCodeListVo> getSapDnCodeListVoList = new ArrayList<>();
        JSONArray jsonArray = new JSONArray();
        List<String> skuList = new ArrayList<>();
        List<ScanDataVo> sapDnCodeList = this.traceTransService.getSapDnCodeList(getDnCodeListDto, Constant.USER_TYPE.USER_CDC, Constant.TRANSTYPE.OUT);
        /*List<ScanDataVo> sapDnCodeListDraft = this.traceTransService.getSapDnCodeList(getDnCodeListDto,Constant.USER_TYPE.USER_CDC,Constant.TRANSTYPE.DRAFT);
        sapDnCodeList.addAll(sapDnCodeListDraft);*/
        log.info("=================getSapDnCodeList--------sapDnCodeList 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
        Map<String, Object> todoInfo = new HashMap<>();
        todoInfo.put("SAP_DO_NO", getDnCodeListDto.getDnCode());
        todoInfo.put("GL", webServerGl);
        String makeXml = WebServerUtil.getMakeXml(todoInfo);
        log.info("=================getWebserver-------- 请求路径 webServerUrl " + webServerUrl);
        // log.info("=================getWebserver-------- 请求账号密码 " + "userName: " + webServerUserName + " passWord: " + webServerPassWord);
        JSONObject jsonBean = WebServerUtil.getWebserver(webServerUrl, webServerUserName, webServerPassWord, makeXml);
        log.info("=================getSapDnCodeList--------jsonBean 返回数据 " + jsonBean);
        log.info("=================getSapDnCodeList--------getWebserver 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (!jsonBean.get("responseCode").equals(BusinessCode.CODE_200)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2031);
        }
        JSONObject cn = jsonBean.getJSONObject("MT_Delivery_Query_Response_RTM_CN");
        Object line = cn.get("Line");
        String shipto = String.valueOf(cn.get("SHIPTO"));
        if (line instanceof JSONArray) {
            jsonArray = (JSONArray) line;
        } else {
            JSONObject line1 = (JSONObject) line;
            if (line1.get("SAP_MATERIAL").toString().equalsIgnoreCase("ERROR")) {
                log.error("TraceMdmQrCodeServiceImpl-getSapDnCodeList ERROR" + line1.get("SAP_DESC").toString());
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2013);
            }
            jsonArray.add(line1);
        }
        if (jsonArray.isEmpty()) {
            log.error("TraceMdmQrCodeServiceImpl-getSapDnCodeList jsonArray is null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2013);
        }
        jsonArray.forEach(js -> {
            GetSapDnCodeListVo getSapDnCodeListVo = new GetSapDnCodeListVo();
            JSONObject js1 = (JSONObject) js;
            String sap_material = js1.get("SAP_MATERIAL").toString();
            //sku名称
            getSapDnCodeListVo.setSkuName(js1.get("SAP_DESC").toString());
            //sku总数量
            String str = js1.get("QTY").toString();
            String skuNum = str.substring(0, str.indexOf("."));
            //skuCode
            getSapDnCodeListVo.setSkuCode(sap_material);
            //sku当前数量
            getSapDnCodeListVo.setSkuNums("");
            if (skuList.contains(sap_material)) {
                getSapDnCodeListVoList.stream().filter(item -> item.getSkuCode().equals(sap_material)).forEach(x -> {
                    String skuNum1 = x.getSkuNum();
                    Integer integer1 = Integer.valueOf(skuNum1);
                    Integer integer2 = Integer.valueOf(skuNum);
                    x.setSkuNum((integer1 += integer2).toString());
                });
            } else {
                getSapDnCodeListVo.setSkuNum(skuNum);
            }
            //当前sku数量信息
            if (!sapDnCodeList.isEmpty()) {
                sapDnCodeList.forEach(x -> {
                    ScanDataVo x1 = (ScanDataVo) x;
                    if (x1.getSkuCode().equals(sap_material)) {
                        //sku当前数量
                        getSapDnCodeListVo.setSkuNums(x1.getSkuNum());
                       /* //sku当前数量（添加缓存的数据）
                        Integer currentSkuNum = StringUtils.isBlank(x1.getSkuNum()) ? 0: Integer.valueOf(x1.getSkuNum());
                        Integer currentSkuNumAll = StringUtils.isBlank( getSapDnCodeListVo.getSkuNums()) ? currentSkuNum : Integer.valueOf(getSapDnCodeListVo.getSkuNums())+ currentSkuNum;
                        getSapDnCodeListVo.setSkuNums(currentSkuNumAll.toString());*/
                    }
                });
            }
            if (!skuList.contains(sap_material)) {
                getSapDnCodeListVoList.add(getSapDnCodeListVo);
                skuList.add(sap_material);
            }
        });
        getSapDnCodeListVoList.forEach(x -> {
            x.setOrder(0);
            if (x.getSkuNum().equals(x.getSkuNums())) {
                x.setOrder(1);
            }
        });
        //skuCode有历史扫码记录带出对应的qrCode和brCode
        if (!sapDnCodeList.isEmpty()) {
            QueryWrapper ttQw = new QueryWrapper();
            ttQw.in("sku_code", skuList);
            ttQw.eq("gy_do_number", getDnCodeListDto.getDnCode());
            ttQw.eq("cust_type", Constant.USER_TYPE.USER_CDC);
            ttQw.eq("trans_type", Constant.TRANSTYPE.OUT);
            List<TraceTrans> list = this.traceTransService.list(ttQw);
            Map<String, List<TraceTrans>> traceTransMap = list.stream().distinct().collect(Collectors.groupingBy(TraceTrans::getSkuCode));
            if (!traceTransMap.isEmpty()) {
                getSapDnCodeListVoList.forEach(item -> {
                    List<TraceTrans> traceTrans = traceTransMap.get(item.getSkuCode());
                    List<QrCodeVo> qVolist = new ArrayList<>();
                    if (!Objects.isNull(traceTrans)) {
                        traceTrans.forEach(x -> {
                            TraceTrans x1 = x;
                            QrCodeVo qVo = new QrCodeVo();
                            qVo.setBarCode(x1.getBeadBarcode());
                            qVo.setQrCode(x1.getQrCode());
                            qVolist.add(qVo);
                            item.setList(qVolist);
                        });
                    }
                });
            }
        }
        List<GetSapDnCodeListVo> getSapDnCodeListVoList_ = getSapDnCodeListVoList.stream().sorted(Comparator.comparing(GetSapDnCodeListVo::getOrder).thenComparing(Comparator.comparing(GetSapDnCodeListVo::getSkuCode))).collect(Collectors.toList());
        // 如果是发货单是cdc入库单则进行提示
        List<TraceTrans> traceTransCdcInList = traceTransService.list(Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getGyDoNumber, getDnCodeListDto.getDnCode())
                .eq(TraceTrans::getCustType, Constant.USER_TYPE.USER_CDC)
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.IN));
        if (!CollectionUtils.isEmpty(traceTransCdcInList)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2115);
        }
        // 如果是发货单是转库入库单则进行提示
        List<TraceTrans> traceTransSpList = traceTransService.list(Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getGyDoNumber, getDnCodeListDto.getDnCode())
                .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP)
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.SPOUT));
        if (!CollectionUtils.isEmpty(traceTransSpList)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2115);
        }

        // 加载缓存信息
        if (loadSpOrCdcCacheList(getDnCodeListDto, getSapDnCodeListVoList_, Constant.USER_TYPE.USER_CDC)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2116);
        }
        ResponseMap.put("list", getSapDnCodeListVoList_);
        //查询订单对应sp信息
        ResponseResult customerInfoByRtmPlant = this.userInfoService.getCustomerInfoByRtmPlant(shipto);
        if (!customerInfoByRtmPlant.getCode().equals(BusinessCode.CODE_OK)) {
            return customerInfoByRtmPlant;
        }
        if (Objects.isNull(customerInfoByRtmPlant.getData())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2072);
        }
        CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByRtmPlant.getData()), CustomerInfo.class);
        ResponseMap.put("sapCode", customerInfo.getCustCode());
        ResponseMap.put("sapName", customerInfo.getCustName());
        log.info("=================getSapDnCodeList 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
        return new ResponseResult(ResponseMap);
    }

    @Override
    public TraceMdmQrCode selectByQrCode(String qrcode) {
        QueryWrapper<TraceMdmQrCode> qw = new QueryWrapper<>();
        qw.eq("qr_code", qrcode);
        qw.orderByDesc("id");
        List<TraceMdmQrCode> traceMdmQrCodes = traceMdmQrCodeMapper.selectList(qw);
        if (traceMdmQrCodes.size() > 0) {
            return traceMdmQrCodes.get(0);
        }
        return null;
    }


    @Override
    @Transactional
    public void syncMdmData() {
        List<SpeGyTraceSyncTraceMaster> speGyTraceSyncTraceMasterList_ = speGyTraceSyncTraceMasterMapper.querySyncData();
//        List<SpeGyTraceSyncTraceMaster> syncTraceMasters_Jd = speGyTraceSyncTraceMasterMapper.queryOmitJdSyncData();
//        log.info("==####中外运的绑定好的条码数据通过中间表保存到溯源系统表操作，查询到trace_mdm_qr_code已存在，且未处理的JD出入数据:{}",JsonUtil.toJSONString(syncTraceMasters_Jd));
//        speGyTraceSyncTraceMasterList_.addAll(syncTraceMasters_Jd);
        List<String> errorList = new ArrayList<>();
        List<SpeGyTraceSyncTraceMaster> speGyTraceSyncTraceMasterList = speGyTraceSyncTraceMasterList_.stream().sorted(Comparator.comparing(SpeGyTraceSyncTraceMaster::getId).reversed()).collect(Collectors.toList());
        List<TraceMdmQrCode> traceMdmQrCodeList = new ArrayList<>();
        List<TraceMdmQrCode> traceMdmQrCodeListSave = new ArrayList<>();
        List<TraceMdmQrCode> traceMdmQrCodes = new ArrayList<>();
        List<SpeGyTraceSyncTraceMaster> outBoundList = new ArrayList<>();
        List<SpeGyTraceSyncTraceMaster> returnList = new ArrayList<>();
        List<SpeGyTraceSyncTraceMaster> outBoundListTp = new ArrayList<>();
        List<SpeGyTraceSyncTraceMaster> returnListTp = new ArrayList<>();

        if (speGyTraceSyncTraceMasterList != null && speGyTraceSyncTraceMasterList.size() > 0) {
            for (SpeGyTraceSyncTraceMaster speGyTraceSyncTraceMaster : speGyTraceSyncTraceMasterList) {
                // 数据校验：barcode、sapCode、qrCode是否存在，
                String barcode = speGyTraceSyncTraceMaster.getBarcode();
                String sapCode = speGyTraceSyncTraceMaster.getSapmatcode();
                String qrCode = speGyTraceSyncTraceMaster.getQrcode();
                // 排除同一批数据中的barcode相同的数据校验或入库
                String errorListKey = barcode + "_" + qrCode;
                if (!errorList.contains(errorListKey)) {
                    errorList.add(errorListKey);
                    // 查库
                    List<TraceProdMaterial> traceProdMaterialList = traceProdMaterialService.getByBarcode(barcode);
                    List<TraceLableQrcode> traceLableQrcodeList = traceLableQrcodeService.getByQrCode(qrCode);
                    List<TraceMdmQrCodeHash> traceMdmQrCodeHashList = traceMdmQrCodeHashService.getByQrCode(qrCode);
                    List<TraceLablePattern> traceLablePatternList = traceLablePatternService.getBySapCode(sapCode);
                    Set<String> traceLableQrcodeLableCodeSet = null;
                    Set<String> traceLablePatternLableCodeSet = null;
                    Set<String> allBarcodeSet = null;
                    if (traceProdMaterialList != null && !traceProdMaterialList.isEmpty()) {
                        allBarcodeSet = traceProdMaterialList.stream().map(TraceProdMaterial::getTireSerialNo).collect(Collectors.toSet());
                    }
                    if (traceLableQrcodeList != null && !traceLableQrcodeList.isEmpty()) {
                        traceLableQrcodeLableCodeSet = traceLableQrcodeList.stream().map(TraceLableQrcode::getLableCode).collect(Collectors.toSet());
                    }
                    if (traceLablePatternList != null && !traceLablePatternList.isEmpty()) {
                        traceLablePatternLableCodeSet = traceLablePatternList.stream().map(TraceLablePattern::getLableCode).collect(Collectors.toSet());
                    }


                    boolean existSapCode = iTraceMdmProductService.existSapCode(sapCode);
                    boolean traceMdmQrCodeExist  = this.traceMdmQrCodeExistCodes(barcode, qrCode);
                    log.info("traceMdmQrCodeExist:{}, barcode：{}, qrCode: {}", traceMdmQrCodeExist, barcode, qrCode);

                    boolean traceTransExist = traceTransService.traceTransExist(barcode, qrCode);

                    boolean saveLogFlag = false;

                    SpeGyTraceSyncTraceMasterLog speGyTraceSyncTraceMasterLog = new SpeGyTraceSyncTraceMasterLog();
                    BeanUtils.copyProperties(speGyTraceSyncTraceMaster, speGyTraceSyncTraceMasterLog);

                    // 1、ExistBarcode
                    if (allBarcodeSet == null || !allBarcodeSet.contains(barcode)) {
                        log.info("!allBarcodeSet.contains({})", barcode);
                        speGyTraceSyncTraceMasterLog.setExistBarcode(0);
                        saveLogFlag = true;
                    } else {
                        speGyTraceSyncTraceMasterLog.setExistBarcode(1);
                    }
                    // 2、ExistSapCode
                    if (!existSapCode) {
                        log.info("Not existSapCode: {}", sapCode);
                        speGyTraceSyncTraceMasterLog.setExistSapCode(0);
                        saveLogFlag = true;
                    } else {
                        speGyTraceSyncTraceMasterLog.setExistSapCode(1);
                    }
                    // 3、ExistQrCode
                    if (!CollectionUtils.isEmpty(traceLableQrcodeList) && !CollectionUtils.isEmpty(traceMdmQrCodeHashList)) {
                        speGyTraceSyncTraceMasterLog.setExistQrCode(1);
                    } else {
                        log.info("Not existQrCode: {}", qrCode);
                        speGyTraceSyncTraceMasterLog.setExistQrCode(0);
                        saveLogFlag = true;
                    }
                    // 4、SameLable
                    if (traceLableQrcodeLableCodeSet != null && traceLablePatternLableCodeSet != null) {
                        if (traceLableQrcodeLableCodeSet.equals(traceLablePatternLableCodeSet)) {
                            speGyTraceSyncTraceMasterLog.setSameLable(1);
                        } else {
                            log.info("traceLableQrcodeLableCodeSet:{}, traceLablePatternLableCodeSet:{}", String.join(",", traceLableQrcodeLableCodeSet), String.join(",", traceLablePatternLableCodeSet));
                            log.info("barcode：{}的lable和qrcode：{}的lablecode不一样", barcode, qrCode);
                            speGyTraceSyncTraceMasterLog.setSameLable(0);
                            saveLogFlag = true;
                        }
                    } else {
                        if (traceLableQrcodeLableCodeSet == null && traceLablePatternLableCodeSet == null) {
                            speGyTraceSyncTraceMasterLog.setSameLable(1);
                            log.info("traceLableQrcodeLableCodeSet、 traceLablePatternLableCodeSet 都为空");
                        } else {
                            log.info("traceLableQrcodeLableCodeSet、 traceLablePatternLableCodeSet 有一个为空的情况");
                            speGyTraceSyncTraceMasterLog.setSameLable(0);
                            saveLogFlag = true;
                        }
                    }

                    if ("return".equalsIgnoreCase(speGyTraceSyncTraceMaster.getStatus())) {
                    } else {
                        // 5、trace_mdm_qr_code是否已经存在barcode和grcode，存在则记录日志并中断执行，不存在则写入溯源表
                        if (traceMdmQrCodeExist) {
                            log.info("traceMdmQrCodeExist is true");
                            speGyTraceSyncTraceMasterLog.setTraceMdmQrCodeExist(1);
                            saveLogFlag = true;
                            //speGyTraceSyncTraceMaster.setIsupdate(1L);
                            //speGyTraceSyncTraceMasterMapper.updateById(speGyTraceSyncTraceMaster);
                        } else {
                            log.info("traceMdmQrCodeExist is false");
                            speGyTraceSyncTraceMasterLog.setTraceMdmQrCodeExist(0);
                        }

                        // 6、trace_trans是否已存在barcode,grcode,isdelete=0，存在则记录日志并中断执行，不存在则写入溯源表
                        if (traceTransExist) {
                            speGyTraceSyncTraceMasterLog.setTraceTransExist(1);
                            //speGyTraceSyncTraceMaster.setIsupdate(1L);
                            //speGyTraceSyncTraceMasterMapper.updateById(speGyTraceSyncTraceMaster);
                            saveLogFlag = true;
                        } else {
                            speGyTraceSyncTraceMasterLog.setTraceTransExist(0);
                        }
                    }

                    SpeGyTraceSyncTraceMasterLog hisLog = speGyTraceSyncTraceMasterLogService.getByMainId(speGyTraceSyncTraceMasterLog.getId());
                    // UAT测试屏蔽数据检查，设置 saveLogFlag = false;
                    if (saveLogFlag) {
                        log.info("save invalid Log: {}", JSON.toJSONString(speGyTraceSyncTraceMasterLog));
                        if (hisLog != null) {
                            speGyTraceSyncTraceMasterLog.setLogId(hisLog.getLogId());
                            speGyTraceSyncTraceMasterLog.setLogUpdated(new Date());
                            speGyTraceSyncTraceMasterLogService.updateById(speGyTraceSyncTraceMasterLog);
                        } else {
                            speGyTraceSyncTraceMasterLogService.saveExDataLog(speGyTraceSyncTraceMasterLog);
                        }
                        continue;
                    } else {
                        if (hisLog != null) {
                            speGyTraceSyncTraceMasterLogService.removeById(hisLog.getLogId());
                        }
                    }

                    TraceMdmQrCode traceMdmQrCode = new TraceMdmQrCode();
                    traceMdmQrCode.setBeadBarcode(barcode);
                    //根据barcode查询productionWeek插入主表
                    QueryWrapper<TraceProdMaterial> pw = new QueryWrapper<>();
                    pw.eq("tire_serial_no", traceMdmQrCode.getBeadBarcode());
                    pw.orderByDesc("id");
                    List<TraceProdMaterial> traceProdMaterial = traceProdMaterialMapper.selectList(pw);
                    if (traceProdMaterial != null && traceProdMaterial.size() > 0) {
                        if (traceProdMaterial.get(0) != null) {
                            traceMdmQrCode.setProductionWeek(traceProdMaterial.get(0).getProductionWeek());
                        }
                    }


                    traceMdmQrCode.setQrCode(qrCode);
                    traceMdmQrCode.setReplacementQrCode(speGyTraceSyncTraceMaster.getReplqrcode());
                    // SP出库 根据外运单号入库，所以 groupingQrCode和gyDoNumber更换
                    traceMdmQrCode.setGyDoNumber(speGyTraceSyncTraceMaster.getGydonumber());
                    ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByCustCode(speGyTraceSyncTraceMaster.getSoldto());
//                    ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByParentCode(speGyTraceSyncTraceMaster.getSoldto());
                    if (customerInfoByCustCode.getCode().equals(BusinessCode.CODE_OK) && customerInfoByCustCode.getData() != null) {
                        CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByCustCode.getData()), CustomerInfo.class);
                        if (customerInfo != null) {
                            ResponseResult customerInfoByParent = userInfoService.getCustomerInfoByCustCode(customerInfo.getParentCode());
                            if (customerInfoByParent.getCode().equals(BusinessCode.CODE_OK) && customerInfoByParent.getData() != null) {
                                CustomerInfo customerInfoParent = JSON.parseObject(JSON.toJSONString(customerInfoByParent.getData()), CustomerInfo.class);
                                if (customerInfoParent != null) {
                                    traceMdmQrCode.setSpCode(customerInfo.getCustCode());
                                    traceMdmQrCode.setSpName(customerInfo.getCustName());
                                }
                            }

                        }
                    }
                    traceMdmQrCode.setGroupingQrCode(speGyTraceSyncTraceMaster.getShipnumber3pl());
                    traceMdmQrCode.setSapMaterialNumber(sapCode);
                    traceMdmQrCode.setTimestamp(speGyTraceSyncTraceMaster.getTimestamp());
                    traceMdmQrCode.setTimeZone(speGyTraceSyncTraceMaster.getTimezone());
                    traceMdmQrCode.setCompleteFlag(speGyTraceSyncTraceMaster.getCpltdflag());
                    if (speGyTraceSyncTraceMaster.getCreated() != null) {
                        traceMdmQrCode.setCreatedTime(speGyTraceSyncTraceMaster.getCreated());
                    } else {
                        traceMdmQrCode.setCreatedTime(new Date());
                    }
                    if (speGyTraceSyncTraceMaster.getUpdated() != null) {
                        traceMdmQrCode.setUpdatedTime(speGyTraceSyncTraceMaster.getUpdated());
                    } else {
                        traceMdmQrCode.setUpdatedTime(new Date());
                    }
                    List<RtmOrderMasterData> rtmOrderMasterDataList = new ArrayList<>();
                    if (StringUtils.isNotBlank(speGyTraceSyncTraceMaster.getRtmorder())) {
                        String s = speGyTraceSyncTraceMaster.getRtmorder().substring(0, 1);
                        if ("L".equalsIgnoreCase(s) || "A".equalsIgnoreCase(s)) {
                            traceMdmQrCode.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);
                        } else {
                            // TODO 临时使用 前缀方式进行匹配
                            if ("T".equalsIgnoreCase(s)) {
                                traceMdmQrCode.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPETM);
                            } else if("Y".equalsIgnoreCase(s)){
                                traceMdmQrCode.setOrderType(Constant.RTMORDERTYPE.RTM_TM_CAR);
                            } else if("J".equalsIgnoreCase(s)){
                                traceMdmQrCode.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPEJD_POP);
                            } else {
                                traceMdmQrCode.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPEJD);
                            }
                            //查询订单信息获取门店信息，将门店信息补充到条码记录信息中
                            if(speGyTraceSyncTraceMaster.getRtmorder()!= null ){
                                //
                                LambdaQueryWrapper<RtmOrderMasterData> queryWrapper = Wrappers.<RtmOrderMasterData>lambdaQuery()
                                        .eq(RtmOrderMasterData::getOrderNo, speGyTraceSyncTraceMaster.getRtmorder())
                                        .orderByDesc(Base::getCreatedTime);
                                rtmOrderMasterDataList = rtmOrderMasterDataMapper.selectList(queryWrapper);
                                if(!CollectionUtils.isEmpty(rtmOrderMasterDataList) ){
                                    traceMdmQrCode.setSpCode(rtmOrderMasterDataList.get(0).getRelCode());
                                    traceMdmQrCode.setSpName(rtmOrderMasterDataList.get(0).getRelName());
                                }
                            }
                        }
                    } else {
                        traceMdmQrCode.setOrderType("0");
                    }
                    traceMdmQrCode.setSource(Constant.SOURCE.CDC_RDC_LINK);
                    traceMdmQrCode.setSkuCode(sapCode);
                    traceMdmQrCode.setSoldTo(speGyTraceSyncTraceMaster.getSoldto());
                    traceMdmQrCode.setRtmOrder(speGyTraceSyncTraceMaster.getRtmorder());
                    traceMdmQrCode.setOrderCode(speGyTraceSyncTraceMaster.getRtmorder());
                    traceMdmQrCode.setRtmStatus(speGyTraceSyncTraceMaster.getStatus());
                    traceMdmQrCodeList.add(traceMdmQrCode);

                    /**
                     * 对于退货的，判断是否是售后退货
                     * 1.天猫养车订单，售后退货需要同步RTM
                     * 2.其他订单售后退货，无需同步RTM
                     */
                    String refundTraceOptType = "";
                    //20240701修改：外运仓售后退货不通过文件告知，通过接口实时告知溯源，此处注释
                    /*if(tpOrderTypeList.contains(traceMdmQrCode.getOrderType()) && !CollectionUtils.isEmpty(rtmOrderMasterDataList)
                            && StringUtils.isNotBlank(rtmOrderMasterDataList.get(0).getSecondLevelOrderStatus())
                            && !tpOrderStatusList.contains(rtmOrderMasterDataList.get(0).getSecondLevelOrderStatus())){
                        //第三方订单，对于非待取消订单，溯源判定为售后退货
                        log.info("==####外运同步的退货成功订单，对于非待取消订单，溯源判定为【售后退货】，第三方订单号:{},订单类型:{},订单二级状态:{}",speGyTraceSyncTraceMaster.getRtmorder(),speGyTraceSyncTraceMaster.getOrderType(),rtmOrderMasterDataList.get(0).getSecondLevelOrderStatus());
                        refundTraceOptType = "4";
                    }*/

                    // 只出库增加qr表数据
                    if (!"Outbound".equalsIgnoreCase(speGyTraceSyncTraceMaster.getStatus())) {
                        //正常状态下normal下status为空所以生成qrcode信息
                        if (org.springframework.util.StringUtils.isEmpty(speGyTraceSyncTraceMaster.getStatus())) {
                            traceMdmQrCodeListSave.add(traceMdmQrCode);
                            // saveTraceTrans(traceMdmQrCode,Constant.TRANSTYPE.OUT);
                        } else {
                            // 退货生成退货记录
                            saveTraceTrans(traceMdmQrCode, Constant.TRANSTYPE.RETURN, refundTraceOptType);
                        }
                    } else {
                        traceMdmQrCodeListSave.add(traceMdmQrCode);
                        // 出库-生成出库记录
                        saveTraceTrans(traceMdmQrCode, Constant.TRANSTYPE.OUT, refundTraceOptType);
                    }


                    if (StringUtils.isNotBlank(speGyTraceSyncTraceMaster.getRtmorder()) && StringUtils.isNotBlank(speGyTraceSyncTraceMaster.getStatus())) {
                        String s = speGyTraceSyncTraceMaster.getRtmorder().substring(0, 1);
                        log.info("speGyTraceSyncTraceMaster：{}", speGyTraceSyncTraceMaster);
                        if (("L".equalsIgnoreCase(s) || "A".equalsIgnoreCase(s)) && speGyTraceSyncTraceMaster.getIsupdate() != 1) {
                            if ("Outbound".equalsIgnoreCase(speGyTraceSyncTraceMaster.getStatus())) {
                                outBoundList.add(speGyTraceSyncTraceMaster);
                            } else {
                                returnList.add(speGyTraceSyncTraceMaster);
                            }
                        }else if( (!"L".equalsIgnoreCase(s) && !"A".equalsIgnoreCase(s)) &&  (speGyTraceSyncTraceMaster.getIsupdate() != 1)){
                            //第三方订单数据保存
                            if ("Outbound".equalsIgnoreCase(speGyTraceSyncTraceMaster.getStatus())) {
                                outBoundListTp.add(speGyTraceSyncTraceMaster);
                            } else {
                                if("4".equals(refundTraceOptType) && !Constant.RTMORDERTYPE.RTM_TM_CAR.equalsIgnoreCase(traceMdmQrCode.getOrderType())){
                                    log.info("==####外运同步的【售后退货】成功订单，非天猫养车售后退货订单则不同步RTM，第三方订单号:{},订单类型:{},退货类型为:{}",speGyTraceSyncTraceMaster.getRtmorder(),speGyTraceSyncTraceMaster.getOrderType(),refundTraceOptType);
                                }else{
                                    returnListTp.add(speGyTraceSyncTraceMaster);
                                }

                            }
                        }
                    }
                    speGyTraceSyncTraceMaster.setIsupdate(1L);
                    speGyTraceSyncTraceMasterMapper.updateById(speGyTraceSyncTraceMaster);

                }

            }

            long startTime = System.currentTimeMillis();
            log.info("==####保存第三方订单出库完成待推送记录start,outBoundListTp:{},startTime:{}",JsonUtil.toJSONString(outBoundListTp),startTime);
            //保存第三方订单出库完成待推送记录
            if(!CollectionUtils.isEmpty(outBoundListTp)){
                try{
                    List<String> orders = outBoundListTp.stream().map(SpeGyTraceSyncTraceMaster::getRtmorder).collect(Collectors.toList()).stream().distinct().collect(Collectors.toList());
                    List<TraceOrderOutPushLog> outPushLogList = new ArrayList<>();
                    for(String orderNo:orders){
                        TraceOrderOutPushLog traceOrderOutPushLog = traceOrderOutPushLogMapper.queryTraceOrderOutPushLogByOrder(orderNo,Constant.TRANSTYPE.OUT);
                        if(traceOrderOutPushLog == null){
                            outPushLogList.add(convertOutPushLog(orderNo,outBoundListTp.get(0)));
                        }
                    }
                    if(!CollectionUtils.isEmpty(outPushLogList)){
                        traceOrderOutPushLogMapper.insertBatch(outPushLogList);
                        log.info("==####第三方订单出库完成待推送记录保存成功，size:{}",outPushLogList.size());
                    }
                }catch (Exception e){
                    e.printStackTrace();
                    log.error("==####保存第三方订单出库完成待推送记录失敗，msg:{}",e.getMessage());
                }
            }
            log.info("==####保存三方订单出库完成待推送记录end ： " + (System.currentTimeMillis() - startTime) + " ms");


            Map<String, List<TraceMdmQrCode>> collect = traceMdmQrCodeList.stream().collect(Collectors.groupingBy(TraceMdmQrCode::getGyDoNumber));
            for (Map.Entry<String, List<TraceMdmQrCode>> entry : collect.entrySet()) {
                if (orderTypeList.contains(entry.getValue().get(0).getOrderType())) {

                    List<RtmOrderMasterData> rtmOrderMasterDataStatus = rtmOrderMasterDataMapper.selectList(new QueryWrapper<RtmOrderMasterData>().lambda().eq(RtmOrderMasterData::getOrderNo, entry.getValue().get(0).getRtmOrder()));
                    if (rtmOrderMasterDataStatus.size() == 0) {
                        rtmOrderMasterDataStatus = rtmOrderMasterDataMapper.selectList(new QueryWrapper<RtmOrderMasterData>().lambda().eq(RtmOrderMasterData::getOrderNo, entry.getValue().get(0).getRtmOrder()).eq(RtmOrderMasterData::getIsDeleted, 1));
                    }
                    if (rtmOrderMasterDataStatus.size() != 0) {
//                    RtmOrderMasterData rtmOrderMasterData = new RtmOrderMasterData();
                        RtmOrderMasterData rtmOrderMasterData = rtmOrderMasterDataStatus.get(0);
                        rtmOrderMasterData.setOrderNo(entry.getValue().get(0).getRtmOrder());
                        rtmOrderMasterData.setGyDoNumber(entry.getValue().get(0).getGyDoNumber());
                        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd");
                        String format = sf.format(new Date());
                        rtmOrderMasterData.setOrderConfirmationTime(format);
                        rtmOrderMasterData.setOrderDeliveryTime(format);
                        if ("Outbound".equalsIgnoreCase(entry.getValue().get(0).getRtmStatus())) {
                            String secondLevelOrderStatus = rtmOrderMasterDataStatus.get(0).getSecondLevelOrderStatus();
                            // 外运推过来的出库数据，在做入库之前，RTM取消
                            if (rtmOrderMasterDataStatus != null && rtmOrderMasterDataStatus.size() > 0 && (secondLevelOrderStatus.equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled) || secondLevelOrderStatus.equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded) || secondLevelOrderStatus.equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled) || secondLevelOrderStatus.equals(Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled))) {
//                                rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
//                                rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                            } else {
                                rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
                                rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
                            }

                        } else {
                            rtmOrderMasterData.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                            rtmOrderMasterData.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                        }
                        rtmOrderMasterData.setOrderType(entry.getValue().get(0).getOrderType());
                        rtmOrderMasterData.setOrderIssueType("1");
//                        rtmOrderMasterData.setCreatedTime(new Date());
                        rtmOrderMasterData.setUpdatedTime(new Date());
                        rtmOrderMasterData.setOutFlag("2");
//                        rtmOrderMasterData.setSource(Constant.SOURCE.CDC_RDC_LINK);
//                        List<RtmOrderMasterData> rtmOrderMasterData1 = rtmOrderMasterDataMapper.selectList(new QueryWrapper<RtmOrderMasterData>().lambda().eq(RtmOrderMasterData::getOrderNo, rtmOrderMasterData.getOrderNo()).eq(RtmOrderMasterData::getOrderStatus, rtmOrderMasterData.getOrderStatus()
//                        ).eq(RtmOrderMasterData::getSecondLevelOrderStatus, rtmOrderMasterData.getSecondLevelOrderStatus()));
//                        if(rtmOrderMasterData1.size()==0){
//                            orderMasterDataList.add(rtmOrderMasterData);
//
//                        }
                        rtmOrderMasterDataMapper.updateById(rtmOrderMasterData);
                    }
                }

            }

            int batchSize = 50;
            int total = traceMdmQrCodeListSave.size();
            int page = total / batchSize;
            if (total % batchSize != 0) {
                page += 1;
            }
            for (int i = 0; i < page; i++) {
                int start = i * batchSize;
                int end = (i + 1) * batchSize;
                if (end > total) {
                    end = total;
                }
                traceMdmQrCodes = traceMdmQrCodeListSave.subList(start, end);
                this.baseMapper.insertBatch(traceMdmQrCodes);
            }

//            int size = orderMasterDataList.size();
//            int page2 = size / batchSize;
//            if (size % batchSize != 0) {
//                page2 += 1;
//            }
//            for (int i = 0; i < page2; i++) {
//                int start2 = i * batchSize;
//                int end2 = (i + 1) * batchSize;
//                if (end2 > size) {
//                    end2 = size;
//                }
//                orderMasterDatas = orderMasterDataList.subList(start2, end2);
//                rtmOrderMasterDataMapper.insertBatch(orderMasterDatas);
//            }

            ExecutorService executor = Executors.newCachedThreadPool();
            executor.submit(() -> {
                try {
                    syncRtm(outBoundList, returnList);
                    syncRtmTp(outBoundListTp, returnListTp);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            });

            //外运出库、退货状态同步RTM 改为同步推送
//            try {
//                syncRtm(outBoundList, returnList);
//                log.info("==####外运京东订单待同步RTM出库、退货状态,出库:{},退货:{}",JsonUtil.toJSONString(outBoundList),JsonUtil.toJSONString(returnList));
//                syncRtmJD(, returnListTp);
//                log.info("==####外运京东订单待同步RToutBoundListJDM出库、退货状态成功！");
//            } catch (ParseException e) {
//                log.info("==####外运京东订单待同步RTM出库、退货状态异常,msg:{},出库:{},退货:{}",e.getMessage(),JsonUtil.toJSONString(outBoundList),JsonUtil.toJSONString(returnList));
//                throw new RuntimeException(e);
//            }

        }
    }

    private boolean traceMdmQrCodeExistCodes(String barcode, String qrCode) {
        LambdaQueryWrapper<TraceMdmQrCode> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TraceMdmQrCode::getBeadBarcode, barcode);
        lqw.eq(TraceMdmQrCode::getQrCode, qrCode);
        // 与过滤唯一索引(is_deleted=0)对齐：软删后允许同码重绑/新插
        lqw.eq(TraceMdmQrCode::getIsDeleted, 0);
        lqw.select(TraceMdmQrCode::getId);
        List<TraceMdmQrCode> result = this.list(lqw);
        if (result != null && result.size() > 0) {
            return true;
        }
        return false;
    }

    /**
     * 保存长尾记录信息
     */
    public void saveTraceTrans(TraceMdmQrCode traceMdmQrCode, String transType, String refundTraceOptType) {
        TraceTrans traceTrans = new TraceTrans();

        List<TraceTrans> list = traceTransService.list(new QueryWrapper<TraceTrans>().lambda()
                .eq(TraceTrans::getBeadBarcode, traceMdmQrCode.getBeadBarcode())
                .eq(TraceTrans::getTransType, transType)
                .eq(TraceTrans::getOrderNo, traceMdmQrCode.getRtmOrder())
                .eq(TraceTrans::getQrCode, traceMdmQrCode.getQrCode()));

        if (list == null || list.size() == 0) {
            traceTrans.setQrCode(traceMdmQrCode.getQrCode());
            traceTrans.setBeadBarcode(traceMdmQrCode.getBeadBarcode());
            traceTrans.setTransType(transType);
            traceTrans.setOrderNo(traceMdmQrCode.getRtmOrder());
            traceTrans.setCustType(Constant.USER_TYPE.USER_CDC);
            traceTrans.setSapCustno(traceMdmQrCode.getReplacementQrCode());
            if (Constant.TRANSTYPE.OUT.equals(transType)) {
                try {
                    log.info("同步仓库编码：{}", traceMdmQrCode.getReplacementQrCode());
                    ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByCustCode(traceMdmQrCode.getReplacementQrCode());
                    log.info("调用接口返回值customerInfoByCustCode：{}", customerInfoByCustCode);
                    if (customerInfoByCustCode != null && customerInfoByCustCode.getCode().equals(BusinessCode.CODE_OK) && customerInfoByCustCode.getData() != null) {
                        CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByCustCode.getData()), CustomerInfo.class);
                        traceTrans.setCustName(customerInfo.getCustName());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            //设置售后退货标识
            if(Constant.TRANSTYPE.RETURN.equalsIgnoreCase(transType) && "4".equals(refundTraceOptType)){
                traceTrans.setRefundTraceOptype(refundTraceOptType);
            }

            traceTrans.setGyDoNumber(traceMdmQrCode.getGyDoNumber());
            traceTrans.setTimeZone(traceMdmQrCode.getTimeZone());
            traceTrans.setSkuCode(traceMdmQrCode.getSapMaterialNumber());
            traceTrans.setTimeStamp(DateUtil.getDate());
            //traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            //traceTrans.setCustType(Constant.USER_TYPE.SUER_RETAILER);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setVersion(0);
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);

            traceTransService.save(traceTrans);
        }

    }

    /**
     * String 转date
     *
     * @param speGyTraceSyncTraceMaster
     * @return
     */
    public String getDate(SpeGyTraceSyncTraceMaster speGyTraceSyncTraceMaster) {
        String timestamp = speGyTraceSyncTraceMaster.getTimestamp();
        //String转Date
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        SimpleDateFormat simpleDateFormatString = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String newTime = null;
        try {
            Date time = simpleDateFormat.parse(timestamp);
            newTime = simpleDateFormatString.format(time);
            System.out.println("转换以后的时间：：" + newTime);//Sun Feb 02 02:02:02 CST 2020
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return newTime;
    }

    public String getcurrentDateStr() {

        //String转Date
        SimpleDateFormat simpleDateFormatString = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String newTime = null;
        try {
            Date time = new Date();
            newTime = simpleDateFormatString.format(time);
            System.out.println("转换以后的时间：：" + newTime);//Sun Feb 02 02:02:02 CST 2020
        } catch (Exception e) {
            e.printStackTrace();
        }
        return newTime;
    }

    public void syncRtm(List<SpeGyTraceSyncTraceMaster> outBoundList, List<SpeGyTraceSyncTraceMaster> returnList) throws ParseException {
        log.info("推送RTM出库outBoundList：{}", outBoundList);
        if (outBoundList != null && outBoundList.size() > 0) {
            //同步RTM
            List<String> orders = outBoundList.stream().map(SpeGyTraceSyncTraceMaster::getRtmorder).collect(Collectors.toList()).stream().distinct().collect(Collectors.toList());
            log.info("推送RTM出库orders：{}", orders);
            OrderStatusForm rtmtoparm = new OrderStatusForm();
            rtmtoparm.setChannel(1);
            rtmtoparm.setOrderNo(orders);
            rtmtoparm.setSubmitShipGoodsDate(this.getDate(outBoundList.get(0)));
            rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
            rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
            tailInteractiveService.toRtm(rtmtoparm);
        }
        log.info("推送RTM退货returnList：{}", returnList);
        if (returnList != null && returnList.size() > 0) {
            List<String> orders = returnList.stream().map(SpeGyTraceSyncTraceMaster::getRtmorder).collect(Collectors.toList()).stream().distinct().collect(Collectors.toList());
            log.info("推送RTM退货orders：{}", orders);

            OrderStatusForm rtmtoparm2 = new OrderStatusForm();
            rtmtoparm2.setChannel(1);
            rtmtoparm2.setOrderNo(orders);
            rtmtoparm2.setCancelDate(this.getDate(returnList.get(0)));
            rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
            rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
            tailInteractiveService.toRtm(rtmtoparm2);
        }
    }
    public void syncRtmTp(List<SpeGyTraceSyncTraceMaster> outBoundList, List<SpeGyTraceSyncTraceMaster> returnList) throws ParseException {
        log.info("==####推送第三方订单RTM出库outBoundList：{}", outBoundList);
        if (outBoundList != null && outBoundList.size() > 0) {
            //同步RTM
            List<String> orders = outBoundList.stream().map(SpeGyTraceSyncTraceMaster::getRtmorder).collect(Collectors.toList()).stream().distinct().collect(Collectors.toList());
            log.info("推送RTM出库orders：{}", orders);
            OrderStatusForm rtmtoparm = new OrderStatusForm();
            rtmtoparm.setChannel(1);
            rtmtoparm.setOrderNo(orders);
            rtmtoparm.setSubmitShipGoodsDate(this.getDate(outBoundList.get(0)));
            rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
            rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
            tailInteractiveService.toRtmJD(rtmtoparm);
        }
        log.info("==####推送第三方订单RTM退货returnList：{}", returnList);
        if (returnList != null && returnList.size() > 0) {
            List<String> orders = returnList.stream().map(SpeGyTraceSyncTraceMaster::getRtmorder).collect(Collectors.toList()).stream().distinct().collect(Collectors.toList());
            log.info("推送RTM退货orders：{}", orders);

            OrderStatusForm rtmtoparm2 = new OrderStatusForm();
            rtmtoparm2.setChannel(1);
            rtmtoparm2.setOrderNo(orders);
            rtmtoparm2.setCancelDate(this.getDate(returnList.get(0)));
            rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
            rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
            tailInteractiveService.toRtmJD(rtmtoparm2);
        }
    }


    @Override
    public void querySyncDataDateDiff(Integer dateDiffType) {
        log.info("TraceMdmQrCodeServiceImpl-querySyncDataDateDiff dateDiffType: " + dateDiffType);

        // HashSet 替代 ArrayList.contains，结果集相同，避免 5 万级订单号 O(n²) 去重
        Set<String> rtmorderSet = new HashSet<>();
        List<SpeGyTraceSyncTraceMaster> speGyTraceSyncTraceMasters = this.speGyTraceSyncTraceMasterMapper.querySyncDataDateDiff(dateDiffType);
        log.info("TraceMdmQrCodeServiceImpl-querySyncDataDateDiff speGyTraceSyncTraceMasters size: " + speGyTraceSyncTraceMasters.size());
        for (SpeGyTraceSyncTraceMaster speGyTraceSyncTraceMaster : speGyTraceSyncTraceMasters) {
            QueryWrapper<TraceMdmQrCode> queryWrapperQw = new QueryWrapper();
            String rtmorder = speGyTraceSyncTraceMaster.getRtmorder();
            if (StringUtils.isNotBlank(rtmorder)) {
                String substring = rtmorder.substring(0, 1);
                if ("L".equalsIgnoreCase(substring) || "A".equalsIgnoreCase(substring)) {
                    if (StringUtils.isNotBlank(speGyTraceSyncTraceMaster.getStatus())) {
                        queryWrapperQw.eq("rtm_order", speGyTraceSyncTraceMaster.getRtmorder());
//                        queryWrapperQw.eq("rtm_status",speGyTraceSyncTraceMaster.getStatus());
                    }
                    rtmorderSet.add(rtmorder);
                }
            }
            if ("return".equalsIgnoreCase(speGyTraceSyncTraceMaster.getStatus())) {
                queryWrapperQw.eq("bead_barcode", speGyTraceSyncTraceMaster.getBarcode());
                queryWrapperQw.eq("qr_code", speGyTraceSyncTraceMaster.getQrcode());
                queryWrapperQw.eq("is_deleted", 0);
                List<TraceMdmQrCode> traceMdmQrCodes = this.baseMapper.selectList(queryWrapperQw);
                log.info("TraceMdmQrCodeServiceImpl-querySyncDataDateDiff traceMdmQrCodes size: " + traceMdmQrCodes.size());
                if (!traceMdmQrCodes.isEmpty()) {
                    QueryWrapper<TraceMdmQrCode> deleteWrapperQw = new QueryWrapper();
                    deleteWrapperQw.eq("bead_barcode", speGyTraceSyncTraceMaster.getBarcode());
//                    deleteWrapperQw.isNull("sp_code");
                    this.baseMapper.delete(deleteWrapperQw);
                }
            }

        }
        log.info("rtmorderListsize: " + rtmorderSet.size());
        if (!rtmorderSet.isEmpty()) {
            for (String s : rtmorderSet) {
                log.info("order_no: " + s);
                QueryWrapper removeQw = new QueryWrapper();
                removeQw.eq("order_no", s);
                removeQw.eq("is_deleted", 0);
                RtmOrderMasterData one = this.rtmOrderMasterDataService.getOne(removeQw);
                if (!Objects.isNull(one)) {
                    if (Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped.equals(one.getSecondLevelOrderStatus()) ||
                            Constant.RTM_ORDER_TWO_LEVEL_STATUS.collected_cancelled.equals(one.getSecondLevelOrderStatus()) ||
                            Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_cancelled.equals(one.getSecondLevelOrderStatus()) ||
                            Constant.RTM_ORDER_TWO_LEVEL_STATUS.delivered_cancelled.equals(one.getSecondLevelOrderStatus())) {
//                        this.rtmOrderMasterDataService.removeById(one.getId());
                    }
                }
            }
        }
    }


    /**
     * 数据统一sql
     *
     * @param dataStatisticsDto
     * @return
     */
    @Override
    public ResponseResult getDataStatistics(DataStatisticsDto dataStatisticsDto, String pageType) throws JsonProcessingException {
        long startTime = System.currentTimeMillis();
        GetDataStatisticsVo getDataStatisticsVo = new GetDataStatisticsVo();
        Integer offset = null;
        Integer size = null;
        String spCodeList = null;
        UserUtilVo userData = UserUtil.getUserData();

        User user = userData.getUser();
        if (!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())) {
            spCodeList = TypeUtil.listToString(userData.getUserDataPermission());
        }
        if (StringUtils.isNotBlank(dataStatisticsDto.getSpName())) {
            dataStatisticsDto.setSpName(dataStatisticsDto.getSpName() + "%");
        }

        if (StringUtils.isNotBlank(dataStatisticsDto.getRtlInFactoryName())) {
            dataStatisticsDto.setRtlInFactoryName(dataStatisticsDto.getRtlInFactoryName() + "%");
        }
        log.info("==####getDataStatistics-当前操作用户信息，user:{},dataStatisticsDto:{},spCodeList:{}",JsonUtil.toJSONString(user),JsonUtil.toJSONString(dataStatisticsDto),JsonUtil.toJSONString(spCodeList));
        log.info("=================getDataStatistics======getDataStatisticsCount star Total " + (System.currentTimeMillis() - startTime) + " ms");
        // 0为全量统计1：为长尾统计
        Integer integer = 0;
        if (Constant.RTMORDERTYPE.RTMORDERTYPE.equals(dataStatisticsDto.getOrderType())) {
            integer = baseMapper.getDataStatisticsCountAll(dataStatisticsDto, spCodeList);
        } else if (Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL.equals(dataStatisticsDto.getOrderType())) {
            //仓库时间转换
            convertCdcOutTime(dataStatisticsDto);
            integer = baseMapper.getDataStatisticsCount(dataStatisticsDto, spCodeList);
        } else {
            integer = baseMapper.getDataStatisticsCountAll(dataStatisticsDto, spCodeList);
        }
        log.info("=================getDataStatistics======getDataStatisticsCount end Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (Constant.PAGETYPE.PAGETYPE_YES.equalsIgnoreCase(pageType)) {
            offset = (dataStatisticsDto.getPageNum() - 1) * dataStatisticsDto.getPageSize();
            size = dataStatisticsDto.getPageSize();
            //总页数
            Integer totalPage = (integer + size - 1) / size;
            getDataStatisticsVo.setPages(totalPage);
        }
        log.info("=================getDataStatistics======DataStatisticsVo star Total " + (System.currentTimeMillis() - startTime) + " ms");
        // 0为全量统计1：为长尾统计
        List<DataStatisticsVo> list = new ArrayList<>();
        if (Constant.RTMORDERTYPE.RTMORDERTYPE.equals(dataStatisticsDto.getOrderType())) {
            log.info("==######断点日志1，orderType:{}",dataStatisticsDto.getOrderType());
            list = baseMapper.getDataStatisticsAll(dataStatisticsDto, offset, size, spCodeList);
        } else if (Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL.equals(dataStatisticsDto.getOrderType())) {
            /*//仓库时间转换
            convertCdcOutTime(dataStatisticsDto);*/
            log.info("==######断点日志2，orderType:{}",dataStatisticsDto.getOrderType());
            list = baseMapper.getDataStatistics(dataStatisticsDto, offset, size, spCodeList);
        } else {
            log.info("==######断点日志3，orderType:{}",dataStatisticsDto.getOrderType());
            list = baseMapper.getDataStatisticsAll(dataStatisticsDto, offset, size, spCodeList);
        }
        if (!CollectionUtils.isEmpty(list)) {
            list.forEach(dataStatisticsVo -> {
                //时间格式转换
                String cdcOutboundTime = dataStatisticsVo.getCdcOutboundTime();
                if (StringUtils.isNotBlank(cdcOutboundTime)) {
                    //判断来源：中外运河cdc 的不一样(cdc是时间戳，cdd_rdc是日期转换)
                    String source = dataStatisticsVo.getSource();
                    if (Objects.equals(source, Constant.SOURCE.WAREHOUSE_LINK)) {
                        try {
                            Date date = new Date(Long.valueOf(cdcOutboundTime));
                            SimpleDateFormat format2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String dateStr = format2.format(date);
                            dataStatisticsVo.setCdcOutboundTime(dateStr);
                        } catch (NumberFormatException e) {
                            log.info("cdc日期转换异常：{}", cdcOutboundTime);
                        }
                    } else if (Objects.equals(source, Constant.SOURCE.CDC_RDC_LINK)) {
                        //20220824155835
                        try {
                            SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
                            Date date = format.parse(cdcOutboundTime);
                            SimpleDateFormat format2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String dateStr = format2.format(date);
                            dataStatisticsVo.setCdcOutboundTime(dateStr);
                        } catch (Exception e) {
                            log.info("cdc-rdc日期转换异常：{}", cdcOutboundTime);
                        }
                    }

                }
            });
        }
//        List<DataStatisticsVo> list = transDataStatisticsMapper.getDataStatistics(dataStatisticsDto, offset, size, spCodeList);
        log.info("=================getDataStatistics======DataStatisticsVo end Total " + (System.currentTimeMillis() - startTime) + " ms");
        // 场景取消（注释）
        //clearDataPropertiesCdcRdcOrderType(dataStatisticsDto, list);
        getDataStatisticsVo.setPageNum(dataStatisticsDto.getPageNum());
        getDataStatisticsVo.setPageSize(dataStatisticsDto.getPageSize());
        getDataStatisticsVo.setTotal(integer);
        getDataStatisticsVo.setList(list);
        getDataStatisticsVo.setSize(list.size());
        log.info("=================getDataStatistics======getDataStatisticsVo end Total " + (System.currentTimeMillis() - startTime) + " ms");
        return new ResponseResult(getDataStatisticsVo);
    }

    /**
     * 售后订单退货统计列表查询
     * @param afterSaleReturnOrderDto
     * @param pageType
     * @return
     * @throws JsonProcessingException
     */
    @Override
    public ResponseResult queryAfterSaleReturnOrder(AfterSaleReturnOrderDto afterSaleReturnOrderDto, String pageType) throws JsonProcessingException {
        long startTime = System.currentTimeMillis();
        QueryAfterSaleReturnOrderVo queryAfterSaleReturnOrderVo = new QueryAfterSaleReturnOrderVo();
        Integer offset = null;
        Integer size = null;
        UserUtilVo userData = UserUtil.getUserData();

        User user = userData.getUser();

        log.info("==####queryAfterSaleReturnOrder-当前操作用户信息，user:{}",JsonUtil.toJSONString(user));

        log.info("=================queryAfterSaleReturnOrder======queryAfterSaleReturnOrderCount star Total " + (System.currentTimeMillis() - startTime) + " ms");
        //售后退货订单数量
        Integer integer = baseMapper.queryAfterSaleReturnOrderCount(afterSaleReturnOrderDto);
        log.info("=================queryAfterSaleReturnOrder======queryAfterSaleReturnOrderCount end Total " + (System.currentTimeMillis() - startTime) + " ms");

        if (Constant.PAGETYPE.PAGETYPE_YES.equalsIgnoreCase(pageType)) {
            offset = (afterSaleReturnOrderDto.getPageNum() - 1) * afterSaleReturnOrderDto.getPageSize();
            size = afterSaleReturnOrderDto.getPageSize();
            //总页数
            Integer totalPage = (integer + size - 1) / size;
            queryAfterSaleReturnOrderVo.setPages(totalPage);
        }

        log.info("=================queryAfterSaleReturnOrder======queryAfterSaleReturnOrderList star Total " + (System.currentTimeMillis() - startTime) + " ms");
        //售后退货订单l列表查询
        List<AfterSaleReturnOrderVo> list = baseMapper.queryAfterSaleReturnOrder(afterSaleReturnOrderDto, offset, size);
        log.info("=================queryAfterSaleReturnOrder======queryAfterSaleReturnOrderList end Total " + (System.currentTimeMillis() - startTime) + " ms");

        queryAfterSaleReturnOrderVo.setPageNum(afterSaleReturnOrderDto.getPageNum());
        queryAfterSaleReturnOrderVo.setPageSize(afterSaleReturnOrderDto.getPageSize());
        queryAfterSaleReturnOrderVo.setTotal(integer);
        queryAfterSaleReturnOrderVo.setList(list);
        queryAfterSaleReturnOrderVo.setSize(list.size());
        log.info("=================queryAfterSaleReturnOrder======queryAfterSaleReturnOrderVo end Total " + (System.currentTimeMillis() - startTime) + " ms");
        return new ResponseResult(queryAfterSaleReturnOrderVo);
    }

    void convertCdcOutTime(DataStatisticsDto dataStatisticsDto) {
        if (dataStatisticsDto.getCdcOutboundTimeDto() != null && StringUtils.isNoneBlank(dataStatisticsDto.getCdcOutboundTimeDto().getStart())) {
            Long longStart = DateUtil.getLongDateofYYYY_MM_DD(dataStatisticsDto.getCdcOutboundTimeDto().getStart());
            dataStatisticsDto.getCdcOutboundTimeDto().setLongStart(longStart);
            dataStatisticsDto.getCdcOutboundTimeDto().setStart(dataStatisticsDto.getCdcOutboundTimeDto().getStart().replace("-", ""));
        }
        if (dataStatisticsDto.getCdcOutboundTimeDto() != null && StringUtils.isNoneBlank(dataStatisticsDto.getCdcOutboundTimeDto().getEnd())) {
            Long longEnd = DateUtil.getLongDateofYYYY_MM_DD(dataStatisticsDto.getCdcOutboundTimeDto().getEnd());
            dataStatisticsDto.getCdcOutboundTimeDto().setLongEnd(longEnd);
            dataStatisticsDto.getCdcOutboundTimeDto().setEnd(dataStatisticsDto.getCdcOutboundTimeDto().getEnd().replace("-", ""));
        }
    }

    /**
     * //(长尾全量统计)数据处理如果是中外运(且是已退货同时退货没成功)的信息，则只展示只需要显示 ：sku编码 条形码 二维码 退货次数，其他都不显示
     * // 根据订单来源进行区分(非外运则进行数据清除只保留4项)
     *
     * @param dataStatisticsDto
     * @param list
     */
    private void clearDataPropertiesCdcRdcOrderType(DataStatisticsDto dataStatisticsDto, List<DataStatisticsVo> list) {
        list.forEach((dataStatisticsVo) -> {
            if (Objects.equals(dataStatisticsVo.getSource(), Constant.SOURCE.CDC_RDC_LINK) && Objects.equals("1", dataStatisticsDto.getOrderType())) {
                if (dataStatisticsVo.getReturnNum() == 0) {
                    convertProperties(dataStatisticsVo);
                } else {
                    //判断 异步同步表中不包含退货记录则数据清除只保留4项
                    List<SpeGyTraceSyncTraceMaster> speGyTraceSyncTraceMasterReturnList = speGyTraceSyncTraceMasterMapper.selectList(Wrappers.<SpeGyTraceSyncTraceMaster>lambdaQuery()
                            .eq(SpeGyTraceSyncTraceMaster::getBarcode, dataStatisticsVo.getBeadBarcode())
                            .eq(SpeGyTraceSyncTraceMaster::getStatus, Constant.TRANSTYPE.RETURN));
                    if (CollectionUtils.isEmpty(speGyTraceSyncTraceMasterReturnList)) {
                        convertProperties(dataStatisticsVo);
                    }
                }
            }
        });
    }

    // 根据订单来源进行区分(非外运则进行数据清除只保留4项)
    private void convertProperties(DataStatisticsVo dataStatisticsVo) {
        dataStatisticsVo.setCdcOutboundTime(null);
        dataStatisticsVo.setCdcOutFactoryName(null);
        dataStatisticsVo.setCdcOutGpsLat(null);
        dataStatisticsVo.setCdcOutGpsLon(null);
        dataStatisticsVo.setCollusionFlag(null);
        dataStatisticsVo.setCompleteFlag(null);
        dataStatisticsVo.setCustName(null);
        dataStatisticsVo.setGroupingQrCode(null);
        dataStatisticsVo.setGyDoNumber(null);
        dataStatisticsVo.setIntegralFlag(null);
        dataStatisticsVo.setOrderConfirmationTime(null);
        dataStatisticsVo.setOrderDeliveryTime(null);
        dataStatisticsVo.setOrderNo(null);
        dataStatisticsVo.setOrderShipmentTime(null);
        dataStatisticsVo.setProductionWeek(null);
        dataStatisticsVo.setRelCollusionFlag(null);
        dataStatisticsVo.setRelInRelType(null);
        dataStatisticsVo.setRelOutRelType(null);
        dataStatisticsVo.setRetailInboundTime(null);
        dataStatisticsVo.setRetailOutboundTime(null);
        dataStatisticsVo.setRtlInFactoryName(null);
        dataStatisticsVo.setRtlInGpsLat(null);
        dataStatisticsVo.setRtlInGpsLon(null);
        dataStatisticsVo.setRtlOutFactoryName(null);
        dataStatisticsVo.setRtlOutGpsLat(null);
        dataStatisticsVo.setRtlOutGpsLon(null);
        dataStatisticsVo.setRtmPlant(null);
        dataStatisticsVo.setSpCode(null);
        dataStatisticsVo.setSpInboundTime(null);
        dataStatisticsVo.setSpInFactoryName(null);
        dataStatisticsVo.setSpInFactoryNo(null);
        dataStatisticsVo.setSpInGpsLat(null);
        dataStatisticsVo.setSpInGpsLon(null);
        dataStatisticsVo.setSpName(null);
        dataStatisticsVo.setSpOutboundTime(null);
        dataStatisticsVo.setSpOutFactoryName(null);
        dataStatisticsVo.setSpOutFactoryNo(null);
        dataStatisticsVo.setSpOutGpsLat(null);
        dataStatisticsVo.setSpOutGpsLon(null);
    }

    /**
     * 后台数据统计导出
     *
     * @param dataStatisticsDto
     * @throws JsonProcessingException
     */
    @Override
    public void downloadDataStatistics(DataStatisticsDto dataStatisticsDto) throws JsonProcessingException {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<DataStatisticsExport> exportList = new ArrayList<>();
        ResponseResult dataStatistics = this.getDataStatistics(dataStatisticsDto, Constant.PAGETYPE.PAGETYPE_NO);
        //ResponseResult dataStatistics = this.transDataStatisticsService.getDataStatistics(dataStatisticsDto, Constant.PAGETYPE.PAGETYPE_NO);
        //Map<String,String> map = this.traceTransService.getTraceTransByStatistics(dataStatisticsDto);
        log.info("=================downloadDataStatistics====== getTraceTransByStatistics ====  Total " + (System.currentTimeMillis() - startTime) + " ms");
        String fileName = "全量数据统计" + "_" + format + ".xlsx";
        try {
            GetDataStatisticsVo getDataStatisticsVo = (GetDataStatisticsVo) dataStatistics.getData();
            getDataStatisticsVo.getList().stream().forEach(x -> {
                DataStatisticsExport dataStatisticsExport = new DataStatisticsExport();
                BeanCopier copier = BeanCopier.create(DataStatisticsVo.class, DataStatisticsExport.class, false);
                copier.copy(x, dataStatisticsExport, null);
//                dataStatisticsExport.setIntegralFlag("N");
//                if(Constant.INTEGTALFLAG.INTEGTALFLAG_YES.equals(x.getIntegralFlag())){
//                    dataStatisticsExport.setIntegralFlag("Y");
//                }
                /*if (x.getBeadBarcode()!=null){
                    if (map!=null){
                        if(map.containsKey(x.getBeadBarcode())){
                            dataStatisticsExport.setBrowsHis(map.get(x.getBeadBarcode()));
                        }
                    }
                }*/

                exportList.add(dataStatisticsExport);
            });
            log.info("=================downloadDataStatistics====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), DataStatisticsExport.class, exportList, fileName);
            log.info("=================downloadDataStatistics======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
        } catch (IOException e) {
            log.error("TraceMdmQrCodeServiceImpl-downloadDataStatistics导出异常:" + e);
        }


    }


    @Override
    public void downloadLongTailDataStatistics(DataStatisticsDto dataStatisticsDto) throws JsonProcessingException {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<LongTailDataStatisticsExport> exportList = new ArrayList<>();
        ResponseResult dataStatistics = this.getDataStatistics(dataStatisticsDto, Constant.PAGETYPE.PAGETYPE_NO);
        String fileName = "直送全量数据统计" + "_" + format + ".xlsx";
        try {
            GetDataStatisticsVo getDataStatisticsVo = (GetDataStatisticsVo) dataStatistics.getData();
            if (getDataStatisticsVo != null && !CollectionUtils.isEmpty(getDataStatisticsVo.getList())) {
                //Map<String,String> map = this.traceTransService.getTraceTransByStatistics(dataStatisticsDto);
                getDataStatisticsVo.getList().stream().forEach(x -> {
                    LongTailDataStatisticsExport longTailDataStatisticsExport = new LongTailDataStatisticsExport();
                    BeanCopier copier = BeanCopier.create(DataStatisticsVo.class, LongTailDataStatisticsExport.class, false);
                    copier.copy(x, longTailDataStatisticsExport, null);
                    /*if (x.getBeadBarcode()!=null){
                        if (map!=null){
                            if(map.containsKey(x.getBeadBarcode())){
                                longTailDataStatisticsExport.setBrowsHis(map.get(x.getBeadBarcode()));
                            }
                        }
                    }*/
                    if("2".equalsIgnoreCase(x.getOrderType())){
                        longTailDataStatisticsExport.setOrderType("JD");
                    } else if("5".equalsIgnoreCase(x.getOrderType())){
                        longTailDataStatisticsExport.setOrderType("JDPOP");
                    }else{
                        longTailDataStatisticsExport.setOrderType("RTM");
                    }
                    exportList.add(longTailDataStatisticsExport);
                });
            }
            log.info("=================downloadLongTailDataStatistics====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), LongTailDataStatisticsExport.class, exportList, fileName);
            log.info("=================downloadLongTailDataStatistics======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
        } catch (IOException e) {
            log.error("TraceMdmQrCodeServiceImpl-downloadLongTailDataStatistics eror:" + e);
        }


    }

    /**
     * 售后订单退货统计导出
     * @param afterSaleReturnOrderDto
     * @throws JsonProcessingException
     */
    @Override
    public void downloadAfterSaleReturnOrder(AfterSaleReturnOrderDto afterSaleReturnOrderDto) throws JsonProcessingException {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<AfterSaleReturnOrderExport> exportList = new ArrayList<>();
        ResponseResult afterSaleReturnOrder = this.queryAfterSaleReturnOrder(afterSaleReturnOrderDto, Constant.PAGETYPE.PAGETYPE_NO);
        String fileName = "售后订单退货统计" + "_" + format + ".xlsx";
        try {
            QueryAfterSaleReturnOrderVo QueryAfterSaleReturnOrderVo = (QueryAfterSaleReturnOrderVo) afterSaleReturnOrder.getData();
            if (QueryAfterSaleReturnOrderVo != null && !CollectionUtils.isEmpty(QueryAfterSaleReturnOrderVo.getList())) {
                QueryAfterSaleReturnOrderVo.getList().stream().forEach(x -> {
                    AfterSaleReturnOrderExport afterSaleReturnOrderExport = new AfterSaleReturnOrderExport();
                    BeanCopier copier = BeanCopier.create(AfterSaleReturnOrderVo.class, AfterSaleReturnOrderExport.class, false);
                    copier.copy(x, afterSaleReturnOrderExport, null);
                    exportList.add(afterSaleReturnOrderExport);
                });
            }
            log.info("=================downloadAfterSaleReturnOrder======exportExcel  start Total " + (System.currentTimeMillis() - startTime) + " ms");
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), AfterSaleReturnOrderExport.class, exportList, fileName);
            log.info("=================downloadAfterSaleReturnOrder======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
        } catch (IOException e) {
            log.error("TraceMdmQrCodeServiceImpl-downloadAfterSaleReturnOrder eror:" + e);
        }
    }


    /**
     * 查看traceTrans是否存在记录
     *
     * @param barcodeList
     * @param barcode
     * @param transType
     * @param custType
     * @return
     */
    public List<TraceTrans> getTraceTransList(List<String> barcodeList, String barcode, String transType, String custType) {
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        if (!Objects.isNull(barcode)) {
            traceTransQueryWrapper.eq("bead_barcode", barcode);
        } else {
            traceTransQueryWrapper.in("bead_barcode", barcodeList);
        }
        traceTransQueryWrapper.eq("trans_type", transType);
        traceTransQueryWrapper.eq("cust_type", custType);
        return this.traceTransService.list(traceTransQueryWrapper);
    }

    public List<TraceTrans> getTraceTransListByBarcodeAndQrcode(String qrcode, String barcode, String transType, String custType) {
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.eq("bead_barcode", barcode);
        traceTransQueryWrapper.eq("qr_code", qrcode);
        traceTransQueryWrapper.eq("trans_type", transType);
        traceTransQueryWrapper.eq("cust_type", custType);
        return this.traceTransService.list(traceTransQueryWrapper);
    }

    public List<TraceTrans> getTraceTransListBySku(List<String> barcodeList, String barcode, String transType, String custType,String skuCode) {
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        if (!Objects.isNull(barcode)) {
            traceTransQueryWrapper.eq("bead_barcode", barcode);
            traceTransQueryWrapper.eq("sku_code",skuCode);
        } else {
            traceTransQueryWrapper.in("bead_barcode", barcodeList);
        }
        traceTransQueryWrapper.eq("trans_type", transType);
        traceTransQueryWrapper.eq("cust_type", custType);
        return this.traceTransService.list(traceTransQueryWrapper);
    }

    /**
     * 查看traceTrans是否存在记录
     *
     * @param
     * @param
     * @param transType
     * @param custType
     * @return
     */
    public List<TraceTrans> getTraceTransListByQrCode(List<String> qrCodeList, String transType, String custType) {

        /*QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.in("qr_code", qrCodeList);
        if (StringUtils.isNotBlank(transType)) {
            traceTransQueryWrapper.eq("trans_type", transType);
        }
        if (StringUtils.isNotBlank(custType)) {
            traceTransQueryWrapper.eq("cust_type", custType);
        }*/

        //sql换一种写法，使用WITH(nolock)防止锁表
        log.info("==####getTraceTransListByQrCode-断点日志-1，qrCodeList:{},transType:{},custType:{}",JsonUtil.toJSONString(qrCodeList), transType, custType);
        return traceTransMapper.getTraceTransListByQrCode(qrCodeList, transType, custType);
    }

    /**
     * 获取操作条数
     * @param orderNo
     * @param transType
     * @param custType
     * @return
     */
    public int getTraceTransCount(String orderNo, String transType, String custType) {
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.eq("order_no", orderNo);
        traceTransQueryWrapper.eq("is_deleted",0);
        if (StringUtils.isNotBlank(transType)) {
            traceTransQueryWrapper.eq("trans_type", transType);
        }
        if (StringUtils.isNotBlank(custType)) {
            traceTransQueryWrapper.eq("cust_type", custType);
        }
        return this.traceTransService.count(traceTransQueryWrapper);
    }


    public List<TraceTrans> getTraceTransListByQrCodeNew(List<String> qrCodeList, String transType, String custType, String gyNumber) {

        /*QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.in("qr_code", qrCodeList);
        if (StringUtils.isNotBlank(transType)) {
            traceTransQueryWrapper.eq("trans_type", transType);
        }
        if (StringUtils.isNotBlank(custType)) {
            traceTransQueryWrapper.eq("cust_type", custType);
        }
        if (StringUtils.isNotBlank(gyNumber)) {
            traceTransQueryWrapper.eq("gy_do_number", gyNumber);
        }*/

        //sql换一种写法，使用WITH(nolock)防止锁表
        log.info("==####getTraceTransListByQrCodeNew-断点日志，qrCodeList:{},transType:{},custType:{},gyNumber:{}",JsonUtil.toJSONString(qrCodeList), transType, custType, gyNumber);
        return traceTransMapper.getTraceTransListByQrCodeNew(qrCodeList, transType, custType, gyNumber);
    }

    /**
     * 查询仓库id是否属于sp
     *
     * @param customerGpsId
     * @return
     */
    public ResponseResult getGpsBean(Integer customerGpsId, Integer customerInfoId) {
        ResponseResult baseCustomerGpsById = userInfoService.getBaseCustomerGpsById(customerGpsId);
        if (!baseCustomerGpsById.getCode().equals(BusinessCode.CODE_OK)) {
            return baseCustomerGpsById;
        }
        if (Objects.isNull(baseCustomerGpsById.getData())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2019);
        }
        BaseCustomerGps gpsBean = JSON.parseObject(JSON.toJSONString(baseCustomerGpsById.getData()), BaseCustomerGps.class);
        if (!gpsBean.getCustId().equals(customerInfoId)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2020);
        }
        return new ResponseResult(gpsBean);
    }

    /**
     * 查看sp身份
     *
     * @return
     */
    public ResponseResult getCustomerInfo(String sapCustno, String custType, String custName) {
        ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByCustCode(sapCustno);
        if (!customerInfoByCustCode.getCode().equals(BusinessCode.CODE_OK)) {
            return customerInfoByCustCode;
        }
        if (Objects.isNull(customerInfoByCustCode.getData())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2014);
        }
        CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByCustCode.getData()), CustomerInfo.class);
        if (!custType.equalsIgnoreCase(customerInfo.getCustType())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2017);
        }
        if (StringUtils.isNotBlank(custName)) {
            if (!customerInfo.getCustName().equals(custName)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2022);
            }
        }
        return new ResponseResult(customerInfo);
    }

    /**
     * 通过条形码查看QrCode/brCode表是否存在数据
     *
     * @param barcodeList
     * @return
     */
    public ResponseResult selectTraceMdmQrCodeByBarcode(List<String> barcodeList, List<String> qrcodeList) {
        if (!barcodeList.isEmpty()) {
            QueryWrapper QrCodesQueryWrapper = new QueryWrapper();
            QrCodesQueryWrapper.in("bead_barcode", barcodeList);
            List<TraceMdmQrCode> traceMdmQrCodes = this.baseMapper.selectList(QrCodesQueryWrapper);
            if (!traceMdmQrCodes.isEmpty()) {
                List<String> beadBarcodeList = traceMdmQrCodes.stream().map(TraceMdmQrCode::getBeadBarcode).distinct().collect(Collectors.toList());
                List<String> reduce = barcodeList.stream().filter(item -> beadBarcodeList.contains(item)).collect(Collectors.toList());
                if (!reduce.isEmpty()) {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2016, reduce);
                }
            }
        }
        if (!qrcodeList.isEmpty()) {
            QueryWrapper TraceMdmQrCodeQueryWrapper_ = new QueryWrapper();
            TraceMdmQrCodeQueryWrapper_.in("qr_code", qrcodeList);
            List<TraceMdmQrCode> selectQrCodeList = this.list(TraceMdmQrCodeQueryWrapper_);
            if (!selectQrCodeList.isEmpty()) {
                List<String> qr = selectQrCodeList.stream().map(TraceMdmQrCode::getQrCode).distinct().collect(Collectors.toList());
                List<String> qrReduce = qrcodeList.stream().filter(item -> qr.contains(item)).collect(Collectors.toList());
                if (!qrReduce.isEmpty()) {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2015, qrReduce);
                }
            }
        }
        return new ResponseResult();
    }

    /**
     * 校验当前二维码条形码是否有重复
     *
     * @param list
     * @return
     */
    public ResponseResult getFilter(List<QrCodeDto> list) {
        //通过Stream流 获得元素出现频率的 Map，键为元素，值为元素出现的次数  过滤出元素出现次数大于 1 (重复元素)的 entry  然后 获得 entry 的键(重复元素)对应的 Stream 最后转为List
        List<String> qrlist = list.stream().collect(Collectors.toMap(qr -> qr.getQrCode(), e -> 1, Integer::sum)).entrySet().stream().filter(qr -> qr.getValue() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
        List<String> brlist = list.stream().collect(Collectors.toMap(br -> br.getBarCode(), e -> 1, Integer::sum)).entrySet().stream().filter(br -> br.getValue() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
        if (qrlist.isEmpty() && brlist.isEmpty()) {
            return new ResponseResult();
        }
        Map map = new HashMap();
        map.put("qrCode", qrlist);
        map.put("barCode", brlist);
        return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2027, map);
    }


    /**
     * 校验当前二维码是否有重复
     *
     * @param list
     * @return
     */
    public ResponseResult getFilterByQrCode(List<String> list) {
        //通过Stream流 获得元素出现频率的 Map，键为元素，值为元素出现的次数  过滤出元素出现次数大于 1 (重复元素)的 entry  然后 获得 entry 的键(重复元素)对应的 Stream 最后转为List
        List<String> qrlist = list.stream().collect(Collectors.toMap(item -> item, e -> 1, Integer::sum)).entrySet().stream().filter(qr -> qr.getValue() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
        if (qrlist.isEmpty()) {
            return new ResponseResult();
        }
        Map map = new HashMap();
        map.put("qrCode", qrlist);
        return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2027, map);
    }

    @Override
    public ResponseResult getSelectBindingByQrCode(String urlQrCode) {
        log.info("TraceMdmQrCodeServiceImpl-getSelectBindingByQrCode 请求： " + urlQrCode);
        if (!UrlUtils.getCheckUrl(urlQrCode)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        String qrCode = UrlUtils.TruncateUrlPage(urlQrCode);
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
        //开始校验二维码
        List<String> qrCodeList = Arrays.asList(qrCode.split("!"));
        if (qrCodeList.size() < 5) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        //版本+唯一二维码 查询当前hash数据是否存在
        QueryWrapper hashQueryWrapper = new QueryWrapper();
        hashQueryWrapper.eq("qr_code", qrCodeList.get(3));
        hashQueryWrapper.eq("version", qrCodeList.get(0));
        TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
        if (Objects.isNull(traceMdmQrCodeHash)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008);
        }
        QueryWrapper qrCodQueryWrapper = new QueryWrapper();
        qrCodQueryWrapper.eq("qr_code", qrCodeList.get(3));
        qrCodQueryWrapper.orderByDesc("id");
        //校验Completed Flag（多活行时取最新）
        List<TraceMdmQrCode> traceMdmQrCodes = this.baseMapper.selectList(qrCodQueryWrapper);
        if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
        }
        TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
        if (traceMdmQrCode.getSource().equals(Constant.SOURCE.CDC_RDC_LINK)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2056);
        }
        if ("X".equalsIgnoreCase(traceMdmQrCode.getCompleteFlag())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2009);
        }
        QueryWrapper productQueryWrapper = new QueryWrapper();
        productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
        TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
        //校验hash
        //hash值计算集合
        GetHashDto getHashDto = new GetHashDto();
        List<GetHashDto> getHashDtoList = new ArrayList<>();
        getHashDto.setVersion(qrCodeList.get(0));
        getHashDto.setSaleCountry(qrCodeList.get(2));
        getHashDto.setQrCode(qrCodeList.get(3));
        getHashDtoList.add(getHashDto);
        ResponseResult hash1 = this.checkInAndOutService.getHash(getHashDtoList);
        if (!hash1.isResult()) {
            return hash1;
        }
        Map<String, String> md5StrMap = (Map<String, String>) hash1.getData();
        String hash = traceMdmQrCodeHash.getHash().toUpperCase(Locale.ROOT);
        log.info("CheckInAndOutServiceImpl-getCheckInAndOut-hash: " + hash);
        Date hashCreatedTime = traceMdmQrCodeHash.getCreatedTime();
        String hashCreatedYearMonth = "";
        if(null != hashCreatedTime) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String hashCreatedDate = sdf.format(hashCreatedTime);
            if(StringUtils.isNotBlank(hashCreatedDate)){
                hashCreatedYearMonth = hashCreatedDate.substring(0,7);
            }
        }
        if (!"2026-03".equalsIgnoreCase(hashCreatedYearMonth) && StringUtils.isBlank(md5StrMap.get(hash))) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2010);
        }
        List<String> qrList = new ArrayList<>();
        qrList.add(qrCodeList.get(3));
        //查看记录是否存在
        List<TraceTrans> TraceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
        if (!TraceTransList.isEmpty()) {
            //删除出库记录
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2051);
           /* List<Integer> traceTransIds = TraceTransList.stream().map(traceTrans -> traceTrans.getTransId()).collect(Collectors.toList());
            traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery().in(TraceTrans::getTransId,traceTransIds));*/
        }
        checkInAndOutVo.setQrCode(qrCodeList.get(3));
        checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
        checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
        checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
        checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
        return new ResponseResult(checkInAndOutVo);
    }

    @Override
    public ResponseResult getSelectBindingByBrCode(String barCode) {
        log.info("TraceMdmQrCodeServiceImpl-getSelectBindingByBrCode 请求： " + barCode);
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
//        //查询条码
//        ResponseResult responseResult = traceProdMaterialService.selectTraceProdMaterialByBrCode(barCode);
//        if (!responseResult.isResult()) {
//            return responseResult;
//        }
//        TraceProdMaterial traceProdMaterial = (TraceProdMaterial) responseResult.getData();
        QueryWrapper qrCodQueryWrapper = new QueryWrapper();
        qrCodQueryWrapper.eq("bead_barcode", barCode);
        qrCodQueryWrapper.orderByDesc("id");
        List<TraceMdmQrCode>  traceMdmQrCodes= baseMapper.selectList(qrCodQueryWrapper);
        if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
        }
        TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
        /**
        TraceMdmQrCode traceMdmQrCode = this.baseMapper.selectOne(qrCodQueryWrapper);
        if (Objects.isNull(traceMdmQrCode)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
        }*/
        QueryWrapper productQueryWrapper = new QueryWrapper();
        productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
        TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
        //校验条形码是否存在
        if (Objects.isNull(traceMdmProduct)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
        }
        //查看记录是否存在
        //List<TraceTrans> TraceTransList = this.getTraceTransList(null, barCode, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
        List<TraceTrans> TraceTransList = this.getTraceTransListByBarcodeAndQrcode(traceMdmQrCode.getQrCode(), barCode, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.USER_CDC);
        if (!TraceTransList.isEmpty()) {
            // cdc这里不再返回错误信息而是将之前的出库单信息、经销商出入库信息全部删除
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2074);
            //List<Integer> traceTransIds = TraceTransList.stream().map(traceTrans -> traceTrans.getTransId()).collect(Collectors.toList());
            //traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery().eq(TraceTrans::getBeadBarcode, barCode));
        }
        checkInAndOutVo.setQrCode(traceMdmQrCode.getQrCode());
        checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
        checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
        checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
        //查询全量二维码信息
        QueryWrapper hashQueryWrapper = new QueryWrapper();
        hashQueryWrapper.eq("qr_code", traceMdmQrCode.getQrCode());
        TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
        checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
        return new ResponseResult(checkInAndOutVo);
    }

    @Override
    public ResponseResult getCheckInAndOutByBrCode(CheckInAndOutDto checkInAndOut) {
        long startTime = System.currentTimeMillis();
        String barCode = checkInAndOut.getBarCode();
        log.info("TraceMdmQrCodeServiceImpl-getCheckInAndOutByBrCode 请求： " + barCode);
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
//        //查询条码
//        ResponseResult responseResult = traceProdMaterialService.selectTraceProdMaterialByBrCode(barCode);
//        if (!responseResult.isResult()) {
//            return responseResult;
//        }
//        TraceProdMaterial traceProdMaterial = (TraceProdMaterial) responseResult.getData();
        QueryWrapper qrCodQueryWrapper = new QueryWrapper();
        qrCodQueryWrapper.eq("bead_barcode", barCode);
        qrCodQueryWrapper.orderByDesc("id");
        List<TraceMdmQrCode>  traceMdmQrCodes= baseMapper.selectList(qrCodQueryWrapper);
        if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2076);
        }
        TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
        if (Constant.COMPLETEFLAG.COMPLETEFLAGX.equalsIgnoreCase(traceMdmQrCode.getCompleteFlag())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2009);
        }
        QueryWrapper productQueryWrapper = new QueryWrapper();
        productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
        TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
        //校验条形码是否存在
        if (Objects.isNull(traceMdmProduct)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
        }
        //查看记录是否入库
        List<TraceTrans> TraceTransList = this.getTraceTransListByBarcodeAndQrcode(traceMdmQrCode.getQrCode(), barCode, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
        if (TraceTransList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2075);
        }
        //查看记录是否出库
        List<TraceTrans> TraceTransList1 = this.getTraceTransListByBarcodeAndQrcode(traceMdmQrCode.getQrCode(), barCode, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
        if (!TraceTransList1.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2074);
        }
        //sp发sp已经发过了提示
//        log.info("TraceMdmQrCodeServiceImpl-getCheckInAndOutByBrCode  spShip ： "+getSelectBindingDto.getSpShip());
//        if(Constant.SOURCE.SP_SHIP.equals(getSelectBindingDto.getSpShip())){
//            //查看记录是否出库
//            List<TraceTrans> spShipTraceTransList1 = this.getTraceTransList(null, barCode, Constant.TRANSTYPE.SPOUT, Constant.USER_TYPE.SUER_SP);
//            if (!spShipTraceTransList1.isEmpty()) {
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2074);
//            }
//        }
        checkInAndOutVo.setQrCode(traceMdmQrCode.getQrCode());
        checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
        checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
        checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
        //查询全量二维码信息
        QueryWrapper hashQueryWrapper = new QueryWrapper();
        hashQueryWrapper.eq("qr_code", traceMdmQrCode.getQrCode());
        //查询二维码是否存在
        TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
        if (Objects.isNull(traceMdmQrCodeHash)) {
            log.info("TraceMdmQrCodeServiceImpl-iTraceMdmQrCodeHashService   traceMdmQrCodeHash is null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008);
        }
//        //查询二维码对应标签是否存在
//        QueryWrapper traceLableQrcodeQueryWrapper = new QueryWrapper();
//        traceLableQrcodeQueryWrapper.eq("intercept_qr_code", traceMdmQrCode.getQrCode());
//        List<TraceLableQrcode> TraceLableQrcodeList = traceLableQrcodeService.list(traceLableQrcodeQueryWrapper);
//        if(TraceLableQrcodeList.isEmpty()){
//            log.info("TraceMdmQrCodeServiceImpl-traceLableQrcodeService   TraceLableQrcodeList is null");
//            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2080);
//        }
        checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
        log.info("=================TraceMdmQrCodeServiceImpl-getCheckInAndOutByBrCode end Total " + (System.currentTimeMillis() - startTime) + " ms");
        return new ResponseResult(checkInAndOutVo);
    }

    @Override
    public ResponseResult getCheckInAndOutByBrCodeNew(CheckInAndOutDto checkInAndOut) {
        long startTime = System.currentTimeMillis();
        String barCode = checkInAndOut.getBarCode();
        log.info("TraceMdmQrCodeServiceImpl-getCheckInAndOutByBrCodeNew 请求： " + barCode);
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
//        //查询条码
//        ResponseResult responseResult = traceProdMaterialService.selectTraceProdMaterialByBrCode(barCode);
//        if (!responseResult.isResult()) {
//            return responseResult;
//        }
//        TraceProdMaterial traceProdMaterial = (TraceProdMaterial) responseResult.getData();
        QueryWrapper qrCodQueryWrapper = new QueryWrapper();
        qrCodQueryWrapper.eq("bead_barcode", barCode);
        qrCodQueryWrapper.orderByDesc("id");
        List<TraceMdmQrCode>  traceMdmQrCodes= baseMapper.selectList(qrCodQueryWrapper);
        if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2076);
        }
        TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
        if (Constant.COMPLETEFLAG.COMPLETEFLAGX.equalsIgnoreCase(traceMdmQrCode.getCompleteFlag())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2009);
        }
        QueryWrapper productQueryWrapper = new QueryWrapper();
        productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
        TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
        //校验条形码是否存在
        if (Objects.isNull(traceMdmProduct)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
        }
        //查看记录是否入库
        List<TraceTrans> TraceTransList = this.getTraceTransListByBarcodeAndQrcode(traceMdmQrCode.getQrCode(), barCode, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_SP);
        if (TraceTransList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2075);
        }
        //查看记录是否出库
        List<TraceTrans> TraceTransList1 = this.getTraceTransListByBarcodeAndQrcode(traceMdmQrCode.getQrCode(), barCode, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
        if (!TraceTransList1.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2074);
        }
        //查询qrCode出库记录
        //List<TraceTrans> traceTransDraftList = this.getTraceTransList(null, barCode, Constant.TRANSTYPE.DRAFT, Constant.USER_TYPE.SUER_SP);
        List<TraceTrans> traceTransDraftList = this.getTraceTransListBySku(null, barCode, Constant.TRANSTYPE.DRAFT, Constant.USER_TYPE.SUER_SP,traceMdmQrCode.getSkuCode());
        if (!CollectionUtils.isEmpty(traceTransDraftList)) {
            TraceTrans traceTransDraft = traceTransDraftList.get(0);
            if (traceTransDraft != null
                    && traceTransDraft.getGyDoNumber() != null
                    && checkInAndOut.getDnCode() != null
                    && !traceTransDraft.getGyDoNumber().equals(checkInAndOut.getDnCode())) {
                return new ResponseResult(Constant.RESULT.FALSE,
                        BusinessCode.CODE_NO,
                        Constant.MESSAGE.CODE_2134.replace("{0}", traceTransDraft.getBeadBarcode()).replace("{1}", traceTransDraft.getGyDoNumber()));
            }
        }
        //sp发sp已经发过了提示
//        log.info("TraceMdmQrCodeServiceImpl-getCheckInAndOutByBrCode  spShip ： "+getSelectBindingDto.getSpShip());
//        if(Constant.SOURCE.SP_SHIP.equals(getSelectBindingDto.getSpShip())){
//            //查看记录是否出库
//            List<TraceTrans> spShipTraceTransList1 = this.getTraceTransList(null, barCode, Constant.TRANSTYPE.SPOUT, Constant.USER_TYPE.SUER_SP);
//            if (!spShipTraceTransList1.isEmpty()) {
//                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2074);
//            }
//        }
        checkInAndOutVo.setQrCode(traceMdmQrCode.getQrCode());
        checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
        checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
        checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
        //查询全量二维码信息
        QueryWrapper hashQueryWrapper = new QueryWrapper();
        hashQueryWrapper.eq("qr_code", traceMdmQrCode.getQrCode());
        //查询二维码是否存在
        TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
        if (Objects.isNull(traceMdmQrCodeHash)) {
            log.info("TraceMdmQrCodeServiceImpl-getCheckInAndOutByBrCodeNew   traceMdmQrCodeHash is null");
            //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008);
            // 二维码哈希值为空则进行标签中查找
            //查询二维码对应标签是否存在
            LambdaQueryWrapper<TraceLableQrcode> traceLableQrcodeQueryWrapper = new LambdaQueryWrapper<>();
            traceLableQrcodeQueryWrapper.eq(TraceLableQrcode::getInterceptQrCode, traceMdmQrCode.getQrCode());
            traceLableQrcodeQueryWrapper.orderByDesc(Base::getId);
            List<TraceLableQrcode> traceLableQrcodeList = traceLableQrcodeService.list(traceLableQrcodeQueryWrapper);
            if (CollectionUtils.isEmpty(traceLableQrcodeList)) {
                //数据正确不应走入此代码，客户的wuli要求
                //标签表中和hash中都不存在则进行默认赋值
                log.info("经销商出库二维码数据校验值全部为空，随机赋值");
                String version = Constant.QRCODE_HASH.VERSION;
                String saleCountry = Constant.QRCODE_HASH.SALECOUNTRY;
                //String hash = "C5C1CC";
                //hash值计算集合
                List<GetHashDto> getHashDtoList = new ArrayList<>();
                GetHashDto getHashDto = new GetHashDto();
                getHashDto.setVersion(version);
                getHashDto.setSaleCountry(saleCountry);
                getHashDto.setQrCode(traceMdmQrCode.getQrCode());
                getHashDtoList.add(getHashDto);
                ResponseResult hash1 = this.getHash(getHashDtoList);
                log.info("=================iTraceMdmQrCodeHashService-getCheckInAndOutByBrCodeNew-getHash end Total " + (System.currentTimeMillis() - startTime) + " ms");
                if (!hash1.isResult()) {
                    return hash1;
                }
                List<String> md5StrMap = (List<String>) hash1.getData();
                String hash = md5StrMap.get(0);
                log.info("iTraceMdmQrCodeHashService-getCheckInAndOutByBrCodeNew-getHash-hash: " + hash);
                checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + version + "!" + "10" + "!" + saleCountry + "!" + traceMdmQrCode.getQrCode() + "!" + hash);
            } else {
                // 二维码全量数据中取值
                TraceLableQrcode traceLableQrcode = traceLableQrcodeList.get(0);
                String complateQrCode = traceLableQrcode.getQrCode();
                checkInAndOutVo.setCompletelyQrCode(complateQrCode);
            }
        } else {
            checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
        }
        log.info("=================TraceMdmQrCodeServiceImpl-getCheckInAndOutByBrCode end Total " + (System.currentTimeMillis() - startTime) + " ms");
        return new ResponseResult(checkInAndOutVo);
    }

    /**
     * 获取hash值
     *
     * @param getHashDto
     * @return
     */
    public ResponseResult getHash(List<GetHashDto> getHashDto) {
        List<String> md5StrMap = new ArrayList<>();
        QueryWrapper verWrapper = new QueryWrapper();
        List<String> verList = getHashDto.stream().map(GetHashDto::getVersion).distinct().collect(Collectors.toList());
        List<String> countryList = getHashDto.stream().map(GetHashDto::getSaleCountry).distinct().collect(Collectors.toList());
        verWrapper.in("version", verList);
        verWrapper.in("sale_country", countryList);
        List<TraceMdmQrCodeVer> qrCodeVerList = this.traceMdmQrCodeVerService.list(verWrapper);
        if (qrCodeVerList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2043);
        }
        //key是版本加国家 value是gyCode
        Map<String, String> traceMdmQrCodeMap = qrCodeVerList.stream().collect(Collectors.toMap(x -> x.getVersion() + x.getSaleCountry(), x -> x.getGycode()));
        getHashDto.forEach(x -> {
            String key = x.getVersion() + x.getSaleCountry();
            log.info("getCheckInAndOutByBrCodeNew-getHash: key: " + key);
            String gyCode = traceMdmQrCodeMap.get(key);
            log.info("getCheckInAndOutByBrCodeNew-getHash: gyCode: " + gyCode);
            if (StringUtils.isNotBlank(gyCode)) {
                String md5Str = MD5Util.getMD5Str(x.getQrCode() + gyCode);
                String md5StrSubstring = md5Str.substring(0, 6).toUpperCase(Locale.ROOT);
                //key是截取的hash值 value是qrCode
                md5StrMap.add(md5StrSubstring);
            }
        });
        log.info("getCheckInAndOutByBrCodeNew-getHash: " + md5StrMap);
        return new ResponseResult(md5StrMap);
    }

    public void qrCodeInsertBatch(List<TraceMdmQrCode> traceMdmQrCodeList) {
        int batchSize = 50;
        int total = traceMdmQrCodeList.size();
        int page = total / batchSize;
        if (total % batchSize != 0) {
            page += 1;
        }
        for (int i = 0; i < page; i++) {
            int start = i * batchSize;
            int end = (i + 1) * batchSize;
            if (end > total) {
                end = total;
            }
            List<TraceMdmQrCode> traceMdmQrCodes = traceMdmQrCodeList.subList(start, end);
            this.baseMapper.insertBatch(traceMdmQrCodes);
        }
    }

    /**
     * 判断是中外运货单还是sap货单
     *
     * @return
     */
    public boolean getCdcRdcLink(String dnCode) {
        String substring = dnCode.substring(0, 2).toUpperCase(Locale.ROOT);
        List<String> list = Arrays.asList("WA", "WT", "WW", "WC", "WS");
        return list.contains(substring);
    }


    @Override
    public ResponseResult alertQueryTraceMdmQrCode() {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        List<TraceMdmQrCode> traceMdmQrCodeLable = this.baseMapper.alertQueryTraceMdmQrCodeLable();
        log.info("traceMdmQrCodeLable end num : " + traceMdmQrCodeLable.size());
        List<TraceMdmQrCode> traceMdmQrCodeBarCode = this.baseMapper.alertQueryTraceMdmQrCodeBarCode();
        log.info("traceMdmQrCodeBarCode end num : " + traceMdmQrCodeBarCode.size());
        List<TraceMdmQrCode> traceMdmQrCodeQrCode = this.baseMapper.alertQueryTraceMdmQrCodeQrCode();
        log.info("traceMdmQrCodeQrCode end num : " + traceMdmQrCodeQrCode.size());
        if (traceMdmQrCodeLable.size() == 0 && traceMdmQrCodeBarCode.size() == 0 && traceMdmQrCodeQrCode.size() == 0) {
            log.info("traceMdmQrCodeQrCode end  enclosure is null");
            return new ResponseResult();
        }
        // 二次校验
        List<TraceMdmQrCode> traceMdmQrCodeSecondCheckData = secondCheckQrcodeData(traceMdmQrCodeLable, traceMdmQrCodeBarCode, traceMdmQrCodeQrCode);
        if (CollectionUtils.isEmpty(traceMdmQrCodeSecondCheckData)) {
            log.info("traceMdmQrCodeQrCode end  enclosure second  is null");
            //清空数据
            traceMdmQrCodeQrCode.clear();
        } else {
            //将没有通过校验的数据集合赋值到原有数据对象集合
            traceMdmQrCodeQrCode = traceMdmQrCodeSecondCheckData;
        }
        SendEmailDto sendEmailDto = new SendEmailDto();
        sendEmailDto.setMessageTitle("Missing statistics for Treacebility master data");
        sendEmailDto.setMessageContent("As of " + format + ", compare with trace master data:\n" +
                "            1. Total missing of barCode master data(table name is trace_prod_material): " + traceMdmQrCodeBarCode.size() + "\n" +
                "            2. Total missing of qr_hash master data(table name is trace_mdm_qr_code_hash): " + traceMdmQrCodeQrCode.size() + "\n" +
                "            3. Total missing data between qr and label(table name is trace_lable_qrcode): " + traceMdmQrCodeLable.size());
        sendEmailDto.setMessageToUser(emailToUserErrorData);
        sendEmailDto.setMissQrAndLabelList(traceMdmQrCodeLable);
        sendEmailDto.setMissBarList(traceMdmQrCodeBarCode);
        sendEmailDto.setMissQrList(traceMdmQrCodeQrCode);
        ResponseResult responseResult = emailService.sendEmailMessagesFile(sendEmailDto);
        log.info("traceMdmQrCodeQrCode responseResult end : " + responseResult);
        return new ResponseResult();
    }

    /**
     * @return List<TraceMdmQrCode> :在标签中没有查询到的数据
     * @description 根据缺失的QrCode，到QR与标签管理表中去查找，找到对应的记录，并插入到二维码主数据中，并且对应记录从缺失的QrCode列表中移除，剩下的无法在QR与标签管理表中找到的记录，则依然保留在邮件提示中
     * @params [traceMdmQrCodeLable, traceMdmQrCodeBarCode, traceMdmQrCodeQrCode]
     * @author dyq
     * @date 2022/8/24
     */
    private List<TraceMdmQrCode> secondCheckQrcodeData(List<TraceMdmQrCode> traceMdmQrCodeLable, List<TraceMdmQrCode> traceMdmQrCodeBarCode, List<TraceMdmQrCode> traceMdmQrCodeQrCode) {
        List<TraceMdmQrCode> traceMdmQrCodeErrorList = new ArrayList<>();
        // 标签缺失数据注释掉
        /*if(!CollectionUtils.isEmpty(traceMdmQrCodeLable)){
            traceMdmQrCodeErrorList.addAll(traceMdmQrCodeLable);
        }*/
        //缺失的中外运条码信息处理
        // @See 2025年9月8日注释此校验保存逻辑，客户提出不要此类****数据
        /*Iterator<TraceMdmQrCode> barCodeIterator = traceMdmQrCodeBarCode.iterator();
        while (barCodeIterator.hasNext()) {
            TraceMdmQrCode traceMdmQrCode = barCodeIterator.next();
            String source = null;
            List<TraceMdmQrCode> traceMdmQrCodeList = traceMdmQrCodeMapper.selectList(Wrappers.<TraceMdmQrCode>lambdaQuery().eq(TraceMdmQrCode::getBeadBarcode, traceMdmQrCode.getBeadBarcode()).eq(Base::getIsDeleted, 0));
            if (!CollectionUtils.isEmpty(traceMdmQrCodeList)) {
                source = traceMdmQrCodeList.get(0).getSource();
            }
            //中外运数据则进行数据处理
            if (Constant.SOURCE.CDC_RDC_LINK.equalsIgnoreCase(source)) {
                // 查询中外运master数据，新增没有则保留错误信息
                List<SpeGyTraceSyncTraceMaster> speGyTraceSyncTraceMasterList = speGyTraceSyncTraceMasterMapper.selectList(Wrappers.<SpeGyTraceSyncTraceMaster>lambdaQuery()
                        .eq(SpeGyTraceSyncTraceMaster::getBarcode, traceMdmQrCode.getBeadBarcode())
                        .orderByDesc(SpeGyTraceSyncTraceMaster::getCreated));
                // 去最新的数据为准
                if (!CollectionUtils.isEmpty(speGyTraceSyncTraceMasterList)) {
                    SpeGyTraceSyncTraceMaster speGyTraceSyncTraceMaster = speGyTraceSyncTraceMasterList.get(0);
                    // 取出skucode
                    String skuCode = speGyTraceSyncTraceMaster.getSapmatcode();
                    String productionWeek = "****";
                    TraceProdMaterial traceProdMaterial = new TraceProdMaterial();
                    traceProdMaterial.setProductionWeek(productionWeek);
                    traceProdMaterial.setTireSerialNo(traceMdmQrCode.getBeadBarcode());
                    traceProdMaterial.setMaterialNo(skuCode);
                    traceProdMaterial.setCreatedTime(new Date());
                    traceProdMaterial.setIsDeleted(0);
                    traceProdMaterial.setSource(6);
                    List<TraceProdMaterial> prodMaterialList = traceProdMaterialService.list(Wrappers.<TraceProdMaterial>lambdaQuery().eq(TraceProdMaterial::getTireSerialNo, traceMdmQrCode.getBeadBarcode())
                            .eq(Base::getIsDeleted, 0));
                    if (CollectionUtils.isEmpty(prodMaterialList)) {
                        traceProdMaterialService.save(traceProdMaterial);
                    }
                    //移除错误信息
                    barCodeIterator.remove();
                }
            }
        }*/
        // 条形码缺失数据注释掉
        /*if(!CollectionUtils.isEmpty(traceMdmQrCodeBarCode)){
            traceMdmQrCodeErrorList.addAll(traceMdmQrCodeBarCode);
        }*/
        if (!CollectionUtils.isEmpty(traceMdmQrCodeQrCode)) {
            traceMdmQrCodeErrorList.addAll(traceMdmQrCodeQrCode);
        }
        Iterator<TraceMdmQrCode> iterator = traceMdmQrCodeErrorList.iterator();
        while (iterator.hasNext()) {
            TraceMdmQrCode traceMdmQrCode = iterator.next();
            // 查询标签表中的数据有数据则进行二维码hash表新增没有则保留错误信息
            List<TraceLableQrcode> traceLableQrcodeList = traceLableQrcodeService.list(Wrappers.<TraceLableQrcode>lambdaQuery()
                    .eq(TraceLableQrcode::getInterceptQrCode, traceMdmQrCode.getQrCode())
                    .orderByDesc(Base::getId));
            // 去最新的数据为准
            if (!CollectionUtils.isEmpty(traceLableQrcodeList)) {
                TraceLableQrcode traceLableQrcode = traceLableQrcodeList.get(0);
                // 取出全量二维码值
                String urlQrCode = traceLableQrcode.getQrCode();
                if (!UrlUtils.getCheckUrl(urlQrCode)) {
                    log.info("urlQrCode  checkUrl fail:{}", urlQrCode);
                    continue;
                }
                String qrCode = UrlUtils.TruncateUrlPage(urlQrCode);
                //开始校验二维码
                List<String> qrCodeList = Arrays.asList(qrCode.split("!"));
                if (qrCodeList.size() < 5) {
                    log.info("urlQrCode  has not  five size :{}", urlQrCode);
                    continue;
                }
                List<TraceMdmQrCodeHash> traceMdmQrCodeHashExitList = iTraceMdmQrCodeHashService.
                        list(Wrappers.<TraceMdmQrCodeHash>lambdaQuery().eq(TraceMdmQrCodeHash::getQrCode, qrCodeList.get(3)));
                if (!CollectionUtils.isEmpty(traceMdmQrCodeHashExitList)) {
                    log.info("urlQrCode has exist :{}", urlQrCode);
                    iterator.remove();
                    continue;
                }
                TraceMdmQrCodeHash traceMdmQrCodeHash = new TraceMdmQrCodeHash();
                traceMdmQrCodeHash.setVersion(qrCodeList.get(0));
                traceMdmQrCodeHash.setSaleCountry(qrCodeList.get(2));
                traceMdmQrCodeHash.setQrCode(qrCodeList.get(3));
                traceMdmQrCodeHash.setHash(qrCodeList.get(4));
                traceMdmQrCodeHash.setCreatedTime(new Date());
                traceMdmQrCodeHash.setUpdatedTime(new Date());
                iTraceMdmQrCodeHashService.save(traceMdmQrCodeHash);
                //移除错误信息
                iterator.remove();
            }
        }
        return traceMdmQrCodeErrorList;
    }

    @Override
    @Transactional
    public ResponseResult getSpCancellationOfOrder(GetSpCancellationOfOrderDto getSpCancellationOfOrderDto) throws JsonProcessingException {
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String usetName = UserUtil.getUserData().getUser().getCode();
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.SUER_SP, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(getSpCancellationOfOrderDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }
        //查询仓库名称
        String factoryName = null;
        BaseCustomerGps baseCustomerGps = (BaseCustomerGps) gpsBean.getData();
        if (baseCustomerGps != null) {
            factoryName = baseCustomerGps.getFactoryName();
        }
        //判断订单是否是天猫订单，如果是天猫订单则进行提示不允许整单退单（调用rtm接口返回订单状态）
        ResponseResult x1 = checkOrderSource(getSpCancellationOfOrderDto.getOrderNo(), 1);
        if (x1 != null) {
            //天猫订单直接取消
            OrderNoRecord orderNoRecord = new OrderNoRecord();
            orderNoRecord.setOrderNo(getSpCancellationOfOrderDto.getOrderNo());
            orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
            orderNoRecordService.save(orderNoRecord);
            QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
            orderNoRecordQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
            orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
            OrderNoRecord one = orderNoRecordService.getOne(orderNoRecordQueryWrapper);
            if (!Objects.isNull(one)) {
                orderNoRecordService.removeById(one.getId());
            }
            //溯源同步rtm订单状态
            OrderStatusForm rtmtoparm2 = new OrderStatusForm();
            rtmtoparm2.setChannel(1);
            rtmtoparm2.setOrderNo(Arrays.asList(getSpCancellationOfOrderDto.getOrderNo()));
            rtmtoparm2.setCancelDate(getcurrentDateStr());
            rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
            rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.tm_cancel_succeeded);
            rtmtoparm2.setRefundTraceOptype(Constant.RTM_CANCEL_ORDER_SINGLE_SCAN_TYPE.TYPE_ONE);
            tailInteractiveService.toRtm(rtmtoparm2);
            return new ResponseResult();
        }
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
        List<TraceTrans> traceTransList = this.traceTransService.list(traceTransQueryWrapper);
        if (traceTransList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrder-traceTransList.isEmpty(): is  null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
        }
        List<TraceTrans> traceTransList_ = traceTransList.stream().filter(item -> Constant.USER_TYPE.SUER_RETAILER.equalsIgnoreCase(item.getCustType())).collect(Collectors.toList());
        if (!traceTransList_.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrder-traceTransList_.isEmpty(): is  not null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2090);
        }
        TraceTrans traceTrans = new TraceTrans();
        traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
        traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
        List<TraceTrans> tList = this.traceTransService.list(traceTransQueryWrapper);
        if (tList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrder-tList.isEmpty(): is  null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095);
        }
        final String customerGpsFactoryName = factoryName;
        //添加记录
        tList.forEach(x -> {
            TraceTrans traceTransBean = new TraceTrans();
            traceTransBean.setQrCode(x.getQrCode());
            traceTransBean.setSapCustno(x.getSapCustno());
            traceTransBean.setCustName(x.getCustName());
            traceTransBean.setCustType(Constant.USER_TYPE.SUER_SP);
            traceTransBean.setTransType(Constant.TRANSTYPE.RETURN);
            traceTransBean.setTimeStamp(DateUtil.getDate());
            traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTransBean.setCreatedTime(new Date());
            traceTransBean.setCreatedBy(usetName);
            traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTransBean.setCustomerGpsId(x.getCustomerGpsId());
            traceTransBean.setVersion(0);
            traceTransBean.setBeadBarcode(x.getBeadBarcode());
            traceTransBean.setGyDoNumber(x.getGyDoNumber());
            traceTransBean.setSkuCode(x.getSkuCode());
            traceTransBean.setLinkType(x.getLinkType());
            traceTransBean.setOrderNo(getSpCancellationOfOrderDto.getOrderNo());
            traceTransBean.setCustomerGpsFactoryName(customerGpsFactoryName);
            traceTransService.save(traceTransBean);
        });
        //退单记录主数据状态
        tList.forEach(x -> {
            QueryWrapper qrQueryWrapper = new QueryWrapper();
            qrQueryWrapper.eq("qr_code", x.getQrCode());
            qrQueryWrapper.eq("bead_barcode", x.getBeadBarcode());
            TraceMdmQrCode traceMdmQrCodeBean = new TraceMdmQrCode();
            traceMdmQrCodeBean.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SY_FALSE);
            this.baseMapper.update(traceMdmQrCodeBean, qrQueryWrapper);
        });
        //删除出库记录
        this.traceTransService.remove(traceTransQueryWrapper);
        OrderNoRecord orderNoRecord = new OrderNoRecord();
        orderNoRecord.setOrderNo(getSpCancellationOfOrderDto.getOrderNo());
        orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
        orderNoRecordService.save(orderNoRecord);
        QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
        orderNoRecordQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
        orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
        OrderNoRecord one = orderNoRecordService.getOne(orderNoRecordQueryWrapper);
        if (!Objects.isNull(one)) {
            orderNoRecordService.removeById(one.getId());
        }
        return new ResponseResult();
    }

    /**
     * 通过订单号查询订单来源
     *
     * @return
     */
    private ResponseResult checkOrderSource(String orderNo, int type) {
        JSONObject json = new JSONObject();
        json.put("orderNo", orderNo);
        JSONObject jsonObject = null;
        log.info("通过订单号获取订单来源传入的参数为：{}", JSON.toJSONString(json));
        try {
            jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12684/v1/getOrderByorderNo", json.toString());
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "微服务调用异常");
        }
        log.info("通过订单号获取订单来源返回的结果为：{}", JSON.toJSONString(jsonObject));
        if (jsonObject.containsKey("data") && Objects.isNull(jsonObject.get("data"))) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2117);
        }
        JSONObject retData = jsonObject.getJSONObject("data");
        RtmOrderVO rtmOrderVO = JSONObject.parseObject(retData.toJSONString(), RtmOrderVO.class);
        if (Objects.nonNull(rtmOrderVO)) {
            if (type == 1) {
                if (Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(rtmOrderVO.getOrderSource())) {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2118);
                }
            } else if (type == 2) {
                // 逐条扫描进行判断（以code值进行判断）
                if (Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(rtmOrderVO.getOrderSource())) {
                    return new ResponseResult(Constant.RESULT.TRUE, BusinessCode.CODE_OK, Constant.MESSAGE.CODE_2118);
                } else {
                    return new ResponseResult(Constant.RESULT.TRUE, BusinessCode.CODE_200, rtmOrderVO.getOrderSource());
                }
            } else if (type == 3) {
                // sp出库判断天猫订单来源（以code值进行判断）
                if (Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(rtmOrderVO.getOrderSource())) {
                    return new ResponseResult(Constant.RESULT.TRUE, BusinessCode.CODE_OK, Constant.MESSAGE.MES_SUCCESS);
                } else {
                    return new ResponseResult(Constant.RESULT.TRUE, BusinessCode.CODE_200, rtmOrderVO.getOrderSource());
                }
            }

        } else {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2117);
        }
        return null;
    }

    @Override
    public ResponseResult cancelOrderQueryQrOrBr(GetSelectBindingDto getSelectBindingDto) throws Exception {
        String custCode = UserUtil.getUserData().getCustomerInfo().getCustCode();
        String barCode = getSelectBindingDto.getBarCode();
        String urlQrCode = getSelectBindingDto.getQrCode();
        JSONObject json = new JSONObject();
        json.put("sapCodeSp", custCode);
        json.put("sapCodeRel", "");
        json.put("orderStatus", Constant.ORDERStATUS.ORDERStATUS_TWO);
        log.info("根据用户code获取取消订单信息传入的参数为：{}", JSON.toJSONString(json));
        JSONObject jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12683/v1/getOrderNumberList", json.toString());
        log.info("根据用户code获取取消订单信息为：{}", JSON.toJSONString(jsonObject));
        if (Objects.isNull(jsonObject.get("data"))) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2101);
        }
        JSONArray retData = jsonObject.getJSONArray("data");
        List<GetOrderNumberListVo> data = JSONObject.parseArray(retData.toJSONString(), GetOrderNumberListVo.class);
        if (data.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2102);
        }
        List<String> orderNoList = data.stream().map(GetOrderNumberListVo::getOrderNo).collect(Collectors.toList());
        //服务商取消订单根据条形码带出信息
        if (StringUtils.isNotBlank(barCode)) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-barCode: " + barCode);
            //返回vo
            CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("bead_barcode", barCode);
            qrCodQueryWrapper.orderByDesc("id");
            List<TraceMdmQrCode> traceMdmQrCodes = this.baseMapper.selectList(qrCodQueryWrapper);
            if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
            }
            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
            QueryWrapper productQueryWrapper = new QueryWrapper();
            productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
            TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
            //校验条形码是否存在
            if (Objects.isNull(traceMdmProduct)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
            }
            //查看记录是否存在
            List<TraceTrans> TraceTransList = this.getTraceTransListByBarcodeAndQrcode(traceMdmQrCode.getQrCode(), barCode, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
            if (TraceTransList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2092);
            }
            List<TraceTrans> traceTransList = this.getTraceTransList(null, barCode, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_RETAILER);
            if (!traceTransList.isEmpty()) {
                //如果是天猫店名单 则不进行判断
                if (StringUtils.isNotBlank(traceTransList.get(0).getOrderNo()) && Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(traceTransList.get(0).getOrderNo().substring(0, 1))) {
                    log.info("天猫订单门店确认收货亦可以逐条退款");
                } else {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2094);
                }
            }
            TraceTrans traceTrans = TraceTransList.get(0);
            //检验出库人与当前登录人是否匹配
            if (!custCode.equalsIgnoreCase(traceTrans.getSapCustno())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2100);
            }
            if (!orderNoList.contains(traceTrans.getOrderNo())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2102);
            }
            checkInAndOutVo.setQrCode(traceMdmQrCode.getQrCode());
            checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
            checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
            //查询全量二维码信息
            QueryWrapper hashQueryWrapper = new QueryWrapper();
            hashQueryWrapper.eq("qr_code", traceMdmQrCode.getQrCode());
            TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
            checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
            return new ResponseResult(checkInAndOutVo);
        }
        log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-barCode: " + urlQrCode);
        //服务商取消订单根据二维码带出信息
        if (!UrlUtils.getCheckUrl(urlQrCode)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        String qrCode = UrlUtils.TruncateUrlPage(urlQrCode);
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
        //开始校验二维码
        List<String> qrCodeList = Arrays.asList(qrCode.split("!"));
        if (qrCodeList.size() < 5) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        //版本+唯一二维码 查询当前hash数据是否存在
        QueryWrapper hashQueryWrapper = new QueryWrapper();
        hashQueryWrapper.eq("qr_code", qrCodeList.get(3));
        hashQueryWrapper.eq("version", qrCodeList.get(0));
        TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
        if (Objects.isNull(traceMdmQrCodeHash)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008);
        }
        QueryWrapper qrCodQueryWrapper = new QueryWrapper();
        qrCodQueryWrapper.eq("qr_code", qrCodeList.get(3));
        qrCodQueryWrapper.orderByDesc("id");
        //校验Completed Flag（多活行时取最新）
        List<TraceMdmQrCode> traceMdmQrCodes = this.baseMapper.selectList(qrCodQueryWrapper);
        if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
        }
        TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
        QueryWrapper productQueryWrapper = new QueryWrapper();
        productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
        TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
        //校验hash
        //hash值计算集合
        GetHashDto getHashDto = new GetHashDto();
        List<GetHashDto> getHashDtoList = new ArrayList<>();
        getHashDto.setVersion(qrCodeList.get(0));
        getHashDto.setSaleCountry(qrCodeList.get(2));
        getHashDto.setQrCode(qrCodeList.get(3));
        getHashDtoList.add(getHashDto);
        ResponseResult hash1 = this.checkInAndOutService.getHash(getHashDtoList);
        if (!hash1.isResult()) {
            return hash1;
        }
        Map<String, String> md5StrMap = (Map<String, String>) hash1.getData();
        String hash = traceMdmQrCodeHash.getHash().toUpperCase(Locale.ROOT);
        log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-hash: " + hash);
        Date hashCreatedTime = traceMdmQrCodeHash.getCreatedTime();
        String hashCreatedYearMonth = "";
        if(null != hashCreatedTime) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String hashCreatedDate = sdf.format(hashCreatedTime);
            if(StringUtils.isNotBlank(hashCreatedDate)){
                hashCreatedYearMonth = hashCreatedDate.substring(0,7);
            }
        }
        if (!"2026-03".equalsIgnoreCase(hashCreatedYearMonth) && StringUtils.isBlank(md5StrMap.get(hash))) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2010);
        }
        List<String> qrList = new ArrayList<>();
        qrList.add(qrCodeList.get(3));
        //查看记录是否存在
        List<TraceTrans> TraceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
        if (TraceTransList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2093);
        }
        List<TraceTrans> traceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_RETAILER);
        if (!traceTransList.isEmpty()) {
            //如果是天猫店名单 则不进行判断
            if (StringUtils.isNotBlank(traceTransList.get(0).getOrderNo()) && Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(traceTransList.get(0).getOrderNo().substring(0, 1))) {
                log.info("天猫订单门店确认收货亦可以逐条退款");
            } else {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2094);
            }
        }
        TraceTrans traceTrans = TraceTransList.get(0);
        //检验出库人与当前登录人是否匹配
        if (!custCode.equalsIgnoreCase(traceTrans.getSapCustno())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2100);
        }
        if (!orderNoList.contains(traceTrans.getOrderNo())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2102);
        }
        checkInAndOutVo.setQrCode(qrCodeList.get(3));
        checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
        checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
        checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
        //checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
        checkInAndOutVo.setCompletelyQrCode(urlQrCode);
        return new ResponseResult(checkInAndOutVo);
    }

    @Override
    @Transactional
    public ResponseResult getSpCancellationOfOrderSingle(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto) throws JsonProcessingException {
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String usetName = UserUtil.getUserData().getUser().getCode();
        if (getSpCancellationOfOrderSingleDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        //校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.getFilter(getSpCancellationOfOrderSingleDto.getList());
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.SUER_SP, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(getSpCancellationOfOrderSingleDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }
        //批量校验
        Map<String, String> map = getSpCancellationOfOrderSingleDto.getList().stream().collect(Collectors.toMap(x -> x.getQrCode(), x -> x.getBarCode()));
        ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES, Constant.TRANSTYPE.OUT);
        if (!checkInAndOut1.isResult()) {
            return checkInAndOut1;
        }
        List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
        List<String> qrList = checkInAndOutVoList.stream().map(x -> x.getQrCode()).collect(Collectors.toList());
        List<TraceTrans> traceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_RETAILER);
        if (!traceTransList.isEmpty()) {
            //如果是天猫店名单 log.info("天猫订单门店确认收货亦可以逐条退款");
            int sign = 0;
            for (TraceTrans traceTrans : traceTransList) {
                String orderNoPrefix = traceTrans.getOrderNo().substring(0, 1);
                if (!Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(orderNoPrefix)) {
                    sign = 1;
                    break;
                } else {
                    sign = 2;
                }
            }
            if (sign == 1) {
                log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-traceTransList.isEmpty(): is not null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2094);
            }
        }
        //查看记录是否存在
        List<TraceTrans> TraceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
        if (TraceTransList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-TraceTransList.isEmpty(): is null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095);
        }
        List<TraceTrans> errorList = TraceTransList.stream().filter(item -> !qrList.contains(item.getQrCode())).collect(Collectors.toList());
        if (!errorList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrderSingle-errorList.isEmpty() is not null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095, errorList);
        }
        checkInAndOutVoList.forEach(x -> {
            QueryWrapper traceTransQueryWrapper = new QueryWrapper();
            TraceTrans traceTrans = new TraceTrans();
            traceTransQueryWrapper.eq("qr_code", x.getQrCode());
            traceTransQueryWrapper.eq("bead_barcode", x.getBarCode());
            traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
            traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
            TraceTrans one = traceTransService.getOne(traceTransQueryWrapper);
            if (!Objects.isNull(one)) {
                //添加退货记录
                TraceTrans traceTransBean = new TraceTrans();
                traceTransBean.setQrCode(one.getQrCode());
                traceTransBean.setSapCustno(one.getSapCustno());
                traceTransBean.setCustName(one.getCustName());
                traceTransBean.setCustType(Constant.USER_TYPE.SUER_SP);
                traceTransBean.setTransType(Constant.TRANSTYPE.RETURN);
                traceTransBean.setTimeStamp(DateUtil.getDate());
                traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
                traceTransBean.setCreatedTime(new Date());
                traceTransBean.setCreatedBy(usetName);
                traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                traceTransBean.setCustomerGpsId(one.getCustomerGpsId());
                traceTransBean.setVersion(0);
                traceTransBean.setBeadBarcode(one.getBeadBarcode());
                traceTransBean.setGyDoNumber(one.getGyDoNumber());
                traceTransBean.setSkuCode(one.getSkuCode());
                traceTransBean.setLinkType(one.getLinkType());
                traceTransBean.setOrderNo(one.getOrderNo());
                traceTransService.save(traceTransBean);
                //修改主数据退单状态
                QueryWrapper qrQueryWrapper = new QueryWrapper();
                qrQueryWrapper.eq("qr_code", one.getQrCode());
                qrQueryWrapper.eq("bead_barcode", one.getBeadBarcode());
                TraceMdmQrCode traceMdmQrCodeBean = new TraceMdmQrCode();
                traceMdmQrCodeBean.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SY_FALSE);
                this.baseMapper.update(traceMdmQrCodeBean, qrQueryWrapper);
                //删除出库记录
                this.traceTransService.removeById(one.getTransId());
                //删除订单出库记录
                QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
                orderNoRecordQueryWrapper.eq("order_no", one.getOrderNo());
                orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
                orderNoRecordService.remove(orderNoRecordQueryWrapper);
            }
            //查询是否是最后一个是的话添加退单完成记录
            QueryWrapper traceTransListQueryWrapper = new QueryWrapper();
            traceTransListQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
            traceTransListQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
            traceTransListQueryWrapper.eq("order_no", one.getOrderNo());
            if (this.traceTransService.count(traceTransListQueryWrapper) <= 0) {
                OrderNoRecord orderNoRecord = new OrderNoRecord();
                orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
                orderNoRecord.setOrderNo(one.getOrderNo());
                orderNoRecordService.save(orderNoRecord);
                //如果是天猫订单则进行通知操作 同步已全部取消的天猫订单
                ResponseResult responseResult = checkOrderSource(one.getOrderNo(), 2);
                if (responseResult.getCode() == BusinessCode.CODE_OK) {
                    OrderStatusForm rtmtoparm2 = new OrderStatusForm();
                    rtmtoparm2.setChannel(1);
                    rtmtoparm2.setOrderNo(Arrays.asList(one.getOrderNo()));
                    rtmtoparm2.setCancelDate(getcurrentDateStr());
                    rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                    rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.tm_cancel_succeeded);
                    tailInteractiveService.toRtm(rtmtoparm2);
                } else if (responseResult.getCode() == BusinessCode.CODE_200) {
                    log.info("取消订单的订单来源是：{}：{}", one.getOrderNo(), responseResult.getMsg());
                } else {
                    log.info("获取订单来源失败，无法更改rtm订单状态:{}", responseResult);
                }
            }
        });
        return new ResponseResult();
    }

    @Override
    public void syncProductionWeekByBarCode() {
        QueryWrapper<TraceMdmQrCode> qw = new QueryWrapper<>();
        List<TraceMdmQrCode> traceMdmQrCodeList = this.baseMapper.selectList(qw);
        log.info("********====traceMdmQrCodeList.size = " + traceMdmQrCodeList.size());
        for (TraceMdmQrCode traceMdmQrCode : traceMdmQrCodeList) {
            QueryWrapper<TraceProdMaterial> pw = new QueryWrapper<>();
            pw.eq("tire_serial_no", traceMdmQrCode.getBeadBarcode());
            pw.orderByDesc("id");
            List<TraceProdMaterial> traceProdMaterial = traceProdMaterialMapper.selectList(pw);
            if (traceProdMaterial != null && traceProdMaterial.size() > 0) {
                if (traceProdMaterial.get(0) != null) {
                    traceMdmQrCode.setProductionWeek(traceProdMaterial.get(0).getProductionWeek());
                    UpdateWrapper<TraceMdmQrCode> uw = new UpdateWrapper<>();
                    uw.eq("bead_barcode", traceMdmQrCode.getBeadBarcode());
                    this.baseMapper.update(traceMdmQrCode, uw);
                }
            }
        }
    }

    /**
     * @throws
     * @Description: 同步数据到tarce master流水表
     * @author liuhaowen
     * @date 2021/11/23 11:00
     */
    @Override
    public void traceMasterSftp() throws Exception {
        log.info("==####traceMasterSftp-断点日志~");
        List<File> files = fileSystemService.downloadFileList(traceMasterPath, ".csv", false);
        log.info("==####traceMasterSftp，fileSize:{}",CollectionUtils.isEmpty(files) ? 0 : files.size());
        if (files != null && files.size() > 0) {
            for (File file : files) {
                String fileName = file.getName();
                log.info("==####traceMasterSftp，当前解析文件名-fileName:" + fileName);
                MultipartFile multipartFile = FileUtil.fileToMultipartFile(file);
                File fileData = FileUtil.multipartFileToFile(multipartFile);
//                receiveData("traceMaster",multipartFile);
                //上传内容不能为空
                if (!multipartFile.isEmpty()) {
                    byte[] bate = multipartFile.getBytes();
                    List<Map<String, Object>> list = CSVUtils.getQrMaterResource(bate);
                    syncMasterByCsv(list,fileName);
                }
                fileSystemService.uploadFile((getTraceMasterSftpBackupsPath() + fileName).trim(), fileData);
                log.info("shangchuanchneggong,fileName:{} ,traceMasterReamrkPath:{}" + fileName, traceMasterReamrkPath);
                fileSystemService.deleteFile("/" + traceMasterPath + fileName);
                fileData.delete();
            }

        }

    }

    public void syncTraceMdmQrCodeVe(){
        log.info("==####中外运的绑定好的条码数据通过中间表保存到溯源系统表中,syncTask start~");
        String lockkey = "schedule:sync";
        String value = UUID.randomUUID().toString()+lockkey;
        try {
            if(!stringRedisTemplate.opsForValue().setIfAbsent(lockkey, value, 110, TimeUnit.MINUTES)){
                log.info("==####中外运的绑定好的条码数据通过中间表保存到溯源系统表中，syncTask，key:{},存在，本次跳过不处理！",value);
                return ;
            }
            log.info("####################-------------lock = "+stringRedisTemplate.opsForValue().get(lockkey));
            traceMdmQrCodeService.querySyncDataDateDiff(Constant.DATEDIFFTYPE.DATEDIFFTYPETWE);
            //对于此前未售出的轮胎-软删除（废弃）
//                traceMdmQrCodeService.thirdPartSyncBarCodeAutoUpdate();
            traceMdmQrCodeService.syncMdmData();
            traceMdmQrCodeVerService.syncVerDate();
            traceMdmQrCodeHashService.syncRecData();
        } catch (Exception e) {
            log.error("==######syncTask error:"+e);
            e.printStackTrace();
        } finally {
            if (value.equals(stringRedisTemplate.opsForValue().get(lockkey))) {
                stringRedisTemplate.delete(lockkey);
            }
        }
    }

    @Override
    public boolean saveBatch(Collection<TraceMdmQrCode> entityList, int batchSize) {
        return super.saveBatch(entityList, batchSize);
    }

    public void syncMasterByCsv(List<Map<String, Object>> list, String fileName) {
        if (list != null && list.size() > 0) {
            //TODO 新增SFTP解析日志保存
            SpeGyTraceSftpAnalysisLog sftpAnalysisLog = new SpeGyTraceSftpAnalysisLog();
            sftpAnalysisLog.setId(JsonUtil.getUUID());
            sftpAnalysisLog.setFileName(fileName);
            sftpAnalysisLog.setAnalysisFileType(TpMasterDataSyncTypeEnum.SYNC_SFTP_TRACE_MASTER.getText());
            sftpAnalysisLog.setCreatedTime(new Date());
            sftpAnalysisLog.setUpdatedTime(new Date());
            //保存解析日志记录
            sftpAnalysisLogMapper.insertOne(sftpAnalysisLog);
            List<SpeGyTraceSftpAnalysisLogDetail> sftpAnalysisLogDetailList = new ArrayList<>();
            //解析总条数
            int analysisTotalCount = list.size();
            //解析失败条数
            int failAnalysisCount = 0;
            //解析成功条数
            int successAnalysisCount = 0;
            Map<String,List<SpeGyTraceSyncTraceMaster>> traceMasterMap = new HashMap<>();

            for (Map<String, Object> map : list) {
                try{
                    String rowid = map.get("ROWID").toString();
                    String barcode = map.get("BARCODE").toString();
                    String qrcode = map.get("QRCODE").toString();
                    String replqrcode = map.get("REPLQRCODE").toString();
                    String gydonumber = map.get("GYDONUMBER").toString();
                    String shipnumber3PL = map.get("SHIPNUMBER3PL").toString();
                    String sapmatcode = map.get("SAPMATCODE").toString();
                    String timestamp = map.get("TIMESTAMP").toString();
                    String timezone = map.get("TIMEZONE").toString();
                    String soldto = null;
                    if (!Objects.isNull(map.get("SOLDTO"))) {
                        soldto = map.get("SOLDTO").toString();
                    }
                    String rtmorder = null;
                    if (!Objects.isNull(map.get("RTMORDER"))) {
                        rtmorder = map.get("RTMORDER").toString();
                    }
                    String status = null;
                    if (!Objects.isNull(map.get("STATUS"))) {
                        status = map.get("STATUS").toString();
                    }

                    //TODO 解析SAP上传.csv文件入库优化：shipnumber3PL和status参数为空或者条码、二维码其一为空的垃圾数据 不进行入库，记录异常日志
                    if((StringUtils.isBlank(shipnumber3PL) && StringUtils.isBlank(status))
                            || (StringUtils.isBlank(barcode) || StringUtils.isBlank(qrcode))){
                        log.info("==####解析SAP上传.csv文件入库优化：shipnumber3PL和status参数为空或者条码、二维码其一为空的垃圾数据 不处理直接过滤，barcode：{}",barcode);
                        //解析失败条数累加
                        failAnalysisCount += 1;
                        sftpAnalysisLog.setIsExistErrorData("1");
                        //汇总解析失败明细
                        SpeGyTraceSftpAnalysisLogDetail sftpAnalysisLogDetail = new SpeGyTraceSftpAnalysisLogDetail();
                        sftpAnalysisLogDetail.setSftpAnalysisId(sftpAnalysisLog.getId());
                        sftpAnalysisLogDetail.setRowNum(failAnalysisCount);
                        sftpAnalysisLogDetail.setCreatedTime(new Date());
                        sftpAnalysisLogDetail.setAnalysisRecordInfo(JsonUtil.toJSONString(map));
                        sftpAnalysisLogDetailList.add(sftpAnalysisLogDetail);
                        continue;
                    }

                    SpeGyTraceSyncTraceMaster speGyTraceSyncTraceMaster = new SpeGyTraceSyncTraceMaster();
                    speGyTraceSyncTraceMaster.setRowid(rowid);
                    speGyTraceSyncTraceMaster.setBarcode(barcode);
                    speGyTraceSyncTraceMaster.setQrcode(qrcode);
                    speGyTraceSyncTraceMaster.setReplqrcode(replqrcode);
                    speGyTraceSyncTraceMaster.setGydonumber(gydonumber);
                    speGyTraceSyncTraceMaster.setShipnumber3pl(shipnumber3PL);
                    speGyTraceSyncTraceMaster.setSapmatcode(sapmatcode);
                    speGyTraceSyncTraceMaster.setTimestamp(timestamp);
                    speGyTraceSyncTraceMaster.setTimezone(timezone);
                    speGyTraceSyncTraceMaster.setCreated(new Date());
                    speGyTraceSyncTraceMaster.setUpdated(new Date());
                    if (StringUtils.isNotBlank(soldto)) {
                        speGyTraceSyncTraceMaster.setSoldto(soldto);
                    }
                    if (StringUtils.isNotBlank(rtmorder)) {
                        speGyTraceSyncTraceMaster.setRtmorder(rtmorder);
                        // 判断是否是京东订单，京东订单则进行类型赋值
                        String s = speGyTraceSyncTraceMaster.getRtmorder().substring(0, 1);
                        switch(s) {
                            case "L":
                            case "A": speGyTraceSyncTraceMaster.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPELONGTAIL);break;
                            case "T": speGyTraceSyncTraceMaster.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPETM);break;
                            case "Y": speGyTraceSyncTraceMaster.setOrderType(Constant.RTMORDERTYPE.RTM_TM_CAR);break;
                            case "J": speGyTraceSyncTraceMaster.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPEJD_POP);break;
                            default: speGyTraceSyncTraceMaster.setOrderType(Constant.RTMORDERTYPE.RTMORDERTYPEJD);
                        }
                    }
                    if (StringUtils.isNotBlank(status)) {
                        speGyTraceSyncTraceMaster.setStatus(status);
                    }
                    //场景一：normal订单再次入normal订单，场景二：长尾订单再次入长尾订单，场景三：normal入长尾订单，长尾订单入normal订单
                    LambdaQueryWrapper<SpeGyTraceSyncTraceMaster> qw = Wrappers.<SpeGyTraceSyncTraceMaster>lambdaQuery();
                    qw.eq(SpeGyTraceSyncTraceMaster::getBarcode, speGyTraceSyncTraceMaster.getBarcode());
                    qw.eq(SpeGyTraceSyncTraceMaster::getQrcode, speGyTraceSyncTraceMaster.getQrcode());
                    //退单数据需要添加状态()
                    /*if (StringUtils.isNotBlank(speGyTraceSyncTraceMaster.getStatus()) && "return".equalsIgnoreCase(speGyTraceSyncTraceMaster.getStatus())) {
                        qw.eq(SpeGyTraceSyncTraceMaster::getStatus, speGyTraceSyncTraceMaster.getStatus());
                    }*/
                    if (StringUtils.isNotBlank(speGyTraceSyncTraceMaster.getStatus())) {
                        qw.eq(SpeGyTraceSyncTraceMaster::getStatus, speGyTraceSyncTraceMaster.getStatus());
                    }
                    if(StringUtils.isNotBlank(speGyTraceSyncTraceMaster.getRtmorder())){
                        qw.eq(SpeGyTraceSyncTraceMaster::getRtmorder, speGyTraceSyncTraceMaster.getRtmorder());
                    }
                    List<SpeGyTraceSyncTraceMaster> speGyTraceSyncTraceMasters = speGyTraceSyncTraceMasterMapper.selectList(qw);
                    //中外运订单可能存在线下退货轮胎但是没有经过系统，因此退货的轮胎可进行二次出入库(因此这里添加)(因此采用删除qrcode和trace记录方式解决)(暂时注释)
//                                    checkNormalSecondQrCodeData(rtmorder, speGyTraceSyncTraceMaster, speGyTraceSyncTraceMasters);
                    //TODO 溯源优化改造：同一批波次单号，若此前存在，则直接覆盖更新
                    if(StringUtils.isBlank(speGyTraceSyncTraceMaster.getStatus()) && StringUtils.isBlank(speGyTraceSyncTraceMaster.getRtmorder())){
                        if(traceMasterMap.containsKey(speGyTraceSyncTraceMaster.getShipnumber3pl())){
                            List<SpeGyTraceSyncTraceMaster> traceSyncTraceMasterList = traceMasterMap.get(speGyTraceSyncTraceMaster.getShipnumber3pl());
                            traceSyncTraceMasterList.add(speGyTraceSyncTraceMaster);
                            traceMasterMap.put(speGyTraceSyncTraceMaster.getShipnumber3pl(),traceSyncTraceMasterList);
                        }else{
                            List<SpeGyTraceSyncTraceMaster> traceSyncTraceMasterList = new ArrayList<>();
                            traceSyncTraceMasterList.add(speGyTraceSyncTraceMaster);
                            traceMasterMap.put(speGyTraceSyncTraceMaster.getShipnumber3pl(),traceSyncTraceMasterList);
                        }
                        successAnalysisCount += 1;
                    }else{
                        if (CollectionUtils.isEmpty(speGyTraceSyncTraceMasters)) {
                            speGyTraceSyncTraceMasterMapper.save(speGyTraceSyncTraceMaster);
                            successAnalysisCount += 1;
                        }else{
                            log.info("==####traceMasterSftp，SFTP文件解析同步，数据重复过滤，barCode：{}，speGyTraceSyncTraceMaster：{}",speGyTraceSyncTraceMaster.getBarcode(),JsonUtil.toJSONString(speGyTraceSyncTraceMaster));
                        }
                    }
                }catch (Exception e){
                    log.error("==####traceMasterSftp-数据同步异常，msg：{}，e：{}",e.getMessage(),e);
                    //解析失败条数累加
                    failAnalysisCount += 1;
                    sftpAnalysisLog.setIsExistErrorData("1");
                    //汇总解析失败明细
                    SpeGyTraceSftpAnalysisLogDetail sftpAnalysisLogDetail = new SpeGyTraceSftpAnalysisLogDetail();
                    sftpAnalysisLogDetail.setSftpAnalysisId(sftpAnalysisLog.getId());
                    sftpAnalysisLogDetail.setRowNum(failAnalysisCount);
                    sftpAnalysisLogDetail.setCreatedTime(new Date());
                    sftpAnalysisLogDetail.setAnalysisRecordInfo(JsonUtil.toJSONString(map));
                    sftpAnalysisLogDetailList.add(sftpAnalysisLogDetail);
                }
            }

            //更新SFTP解析日志
            sftpAnalysisLog.setUpdatedTime(new Date());
            sftpAnalysisLog.setTotalAnalysisCount(analysisTotalCount);
            sftpAnalysisLog.setFailAnalysisCount(failAnalysisCount);
            sftpAnalysisLog.setSuccessAnalysisCount(successAnalysisCount);
            sftpAnalysisLogMapper.updateSftpAnalysisLogById(sftpAnalysisLog);

            log.info("==####traceMasterSftp，SFTP文件解析同步，文件名，fileName：{}，SFTP解析日志更新成功，解析失败明细-size：{}",fileName,sftpAnalysisLogDetailList.size());

            //解析失败明细保存
            if(!CollectionUtils.isEmpty(sftpAnalysisLogDetailList)){
                List<List<SpeGyTraceSftpAnalysisLogDetail>> partition = ListUtils.partition(sftpAnalysisLogDetailList, 200);
                for(List<SpeGyTraceSftpAnalysisLogDetail> analysisLogDetailList : partition){
                    sftpAnalysisLogDetailMapper.insertBatch(analysisLogDetailList);
                }
            }

            //TODO 对外运上传的条码二维码绑定数据 以波次单号进行更新覆盖
            if(!traceMasterMap.isEmpty() && traceMasterMap.size() > 0){
                traceMasterDataUpdateOverride(traceMasterMap);
            }

//                            //同步RTM
//                            OrderStatusForm rtmtoparm = new OrderStatusForm();
//                            rtmtoparm.setChannel(1);
//                            rtmtoparm.setOrderNo(outBoundList);
//                            rtmtoparm.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESIX);
//                            rtmtoparm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
//                            tailInteractiveService.toRtm(rtmtoparm);
//
//                            OrderStatusForm rtmtoparm2 = new OrderStatusForm();
//                            rtmtoparm2.setChannel(1);
//                            rtmtoparm2.setOrderNo(returnList);
//                            rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
//                            rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
//                            tailInteractiveService.toRtm(rtmtoparm);
        }
    }

    /**
     * 由于二维码二次可进行出入库，因此执行该方法将之前的数据删除（若不使用则直接注释）
     *
     * @param rtmorder
     * @param speGyTraceSyncTraceMaster  中外运新传入数据
     * @param speGyTraceSyncTraceMasters 已入溯源系统数据
     */
    void checkNormalSecondQrCodeData(String rtmorder, SpeGyTraceSyncTraceMaster speGyTraceSyncTraceMaster, List<SpeGyTraceSyncTraceMaster> speGyTraceSyncTraceMasters) {
        if (!CollectionUtils.isEmpty(speGyTraceSyncTraceMasters)) {
            //中外运正常订单，单子二次进入则进行数据更改(gyNumber不一样，条件为二维码+条形码+gyNumber)(normal+长尾订单)
            // if (StringUtils.isBlank(rtmorder)){
            long count = speGyTraceSyncTraceMasters.stream().filter(spe -> Objects.equals(spe.getGydonumber(), speGyTraceSyncTraceMaster.getGydonumber()) &&
                    Objects.equals(spe.getBarcode(), speGyTraceSyncTraceMaster.getBarcode()) &&
                    Objects.equals(spe.getQrcode(), speGyTraceSyncTraceMaster.getQrcode())).count();
            if (count <= 0) {
                // (不一样的单子，但是二维码数据一样)，因此删除单子并处理二维码数据,打印日志进行数据保留查看
                List<Long> speIdList = speGyTraceSyncTraceMasters.stream().map(SpeGyTraceSyncTraceMaster::getId).collect(Collectors.toList());
                speGyTraceSyncTraceMasterMapper.deleteBatchIds(speIdList);
                log.info("删除的重复推送（不一样的发货单号）的数据为：{},新数据为：{}", speGyTraceSyncTraceMasters, speGyTraceSyncTraceMaster);
                // 查询二维码信息
                List<TraceMdmQrCode> traceMdmQrCodeList = traceMdmQrCodeMapper.selectList(Wrappers.<TraceMdmQrCode>lambdaQuery()
                        .eq(TraceMdmQrCode::getBeadBarcode, speGyTraceSyncTraceMaster.getBarcode())
                        .orderByDesc(Base::getId));
                if (!CollectionUtils.isEmpty(traceMdmQrCodeList)) {
                    List<String> beadBarcodeList = traceMdmQrCodeList.stream().map(TraceMdmQrCode::getBeadBarcode).collect(Collectors.toList());
                    List<TraceTrans> transList = traceTransService.list(Wrappers.<TraceTrans>lambdaQuery().in(TraceTrans::getBeadBarcode, beadBarcodeList));
                    if (!CollectionUtils.isEmpty(transList)) {
                        //删除出入库记录信息
                        traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery().in(TraceTrans::getBeadBarcode, beadBarcodeList));
                    }
                    //删除之前的二维码信息
                    traceMdmQrCodeMapper.delete(Wrappers.<TraceMdmQrCode>lambdaQuery().in(TraceMdmQrCode::getBeadBarcode, beadBarcodeList));
                    //TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeList.get(0);
                    //againSaveTraceMdmQrCode(speGyTraceSyncTraceMaster, traceMdmQrCode);
                }
                speGyTraceSyncTraceMasterMapper.save(speGyTraceSyncTraceMaster);
            } else {
                //log.info("数据一致不需要再次入库");
            }
            // }
        }
    }

    /**
     * 外运上传条码二维码绑定数据 先清理旧数据 再保存新数据（支持外运数据更换）
     * @param traceMasterMap
     */
    void traceMasterDataUpdateOverride(Map<String,List<SpeGyTraceSyncTraceMaster>> traceMasterMap) {
        //遍历清理 保存新的一批波次数据
        for(String shipUmber3pl : traceMasterMap.keySet()){
            List<SpeGyTraceSyncTraceMaster> syncTraceMasterList = traceMasterMap.get(shipUmber3pl);
            //旧数据清理
            speGyTraceSyncTraceMasterMapper.delete(Wrappers.<SpeGyTraceSyncTraceMaster>lambdaQuery().eq(SpeGyTraceSyncTraceMaster::getShipnumber3pl, shipUmber3pl));
            traceMdmQrCodeMapper.delete(Wrappers.<TraceMdmQrCode>lambdaQuery().eq(TraceMdmQrCode::getGroupingQrCode, shipUmber3pl));
            traceTransMapper.delete(Wrappers.<TraceTrans>lambdaQuery().eq(TraceTrans::getGyDoNumber, shipUmber3pl));
            log.info("==####traceMasterSftp-外运上传条码二维码绑定数据，此前旧波次单号：{}，size：{}，那批数据清理成功！",shipUmber3pl,syncTraceMasterList.size());
            for(SpeGyTraceSyncTraceMaster traceSyncTraceMaster : syncTraceMasterList){
                speGyTraceSyncTraceMasterMapper.save(traceSyncTraceMaster);
            }
            log.info("==####traceMasterSftp-外运上传条码二维码绑定数据，新批次波次单号：{}，size：{}，数据保存成功！",shipUmber3pl,syncTraceMasterList.size());
        }
    }

    /**
     * @return void
     * @description 重新保存二维码数据信息
     * @params [speGyTraceSyncTraceMaster, traceMdmQrCode]
     * @author dyq
     * @date 2022/8/24
     */
    void againSaveTraceMdmQrCode(SpeGyTraceSyncTraceMaster speGyTraceSyncTraceMaster, TraceMdmQrCode traceMdmQrCode) {
        //修改二维码信息
        traceMdmQrCode.setGyDoNumber(speGyTraceSyncTraceMaster.getGydonumber());
        traceMdmQrCode.setBeadBarcode(speGyTraceSyncTraceMaster.getBarcode());
        //根据barcode查询productionWeek插入主表
        QueryWrapper<TraceProdMaterial> pw = new QueryWrapper<>();
        pw.eq("tire_serial_no", traceMdmQrCode.getBeadBarcode());
        pw.orderByDesc("id");
        List<TraceProdMaterial> traceProdMaterial = traceProdMaterialMapper.selectList(pw);
        if (traceProdMaterial != null && traceProdMaterial.size() > 0) {
            if (traceProdMaterial.get(0) != null) {
                traceMdmQrCode.setProductionWeek(traceProdMaterial.get(0).getProductionWeek());
            }
        }
        traceMdmQrCode.setQrCode(speGyTraceSyncTraceMaster.getQrcode());
        traceMdmQrCode.setReplacementQrCode(speGyTraceSyncTraceMaster.getReplqrcode());
        // SP出库 根据外运单号入库，所以 groupingQrCode和gyDoNumber更换
        traceMdmQrCode.setGyDoNumber(speGyTraceSyncTraceMaster.getGydonumber());
        ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByCustCode(speGyTraceSyncTraceMaster.getSoldto());
        if (customerInfoByCustCode.getCode().equals(BusinessCode.CODE_OK) && customerInfoByCustCode.getData() != null) {
            CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByCustCode.getData()), CustomerInfo.class);
            if (customerInfo != null) {
                ResponseResult customerInfoByParent = userInfoService.getCustomerInfoByCustCode(customerInfo.getParentCode());
                if (customerInfoByParent.getCode().equals(BusinessCode.CODE_OK) && customerInfoByParent.getData() != null) {
                    CustomerInfo customerInfoParent = JSON.parseObject(JSON.toJSONString(customerInfoByParent.getData()), CustomerInfo.class);
                    if (customerInfoParent != null) {
                        traceMdmQrCode.setSpCode(customerInfo.getCustCode());
                        traceMdmQrCode.setSpName(customerInfo.getCustName());
                    }
                }

            }
        }
        traceMdmQrCode.setGroupingQrCode(speGyTraceSyncTraceMaster.getShipnumber3pl());
        traceMdmQrCode.setSapMaterialNumber(speGyTraceSyncTraceMaster.getSapmatcode());
        traceMdmQrCode.setTimestamp(speGyTraceSyncTraceMaster.getTimestamp());
        traceMdmQrCode.setTimeZone(speGyTraceSyncTraceMaster.getTimezone());
        traceMdmQrCode.setCompleteFlag(speGyTraceSyncTraceMaster.getCpltdflag());
        if (speGyTraceSyncTraceMaster.getCreated() != null) {
            traceMdmQrCode.setCreatedTime(speGyTraceSyncTraceMaster.getCreated());
        } else {
            traceMdmQrCode.setCreatedTime(new Date());
        }
        if (speGyTraceSyncTraceMaster.getUpdated() != null) {
            traceMdmQrCode.setUpdatedTime(speGyTraceSyncTraceMaster.getUpdated());
        } else {
            traceMdmQrCode.setUpdatedTime(new Date());
        }
        traceMdmQrCode.setSource(Constant.SOURCE.CDC_RDC_LINK);
        traceMdmQrCode.setSkuCode(speGyTraceSyncTraceMaster.getSapmatcode());
        traceMdmQrCode.setSoldTo(speGyTraceSyncTraceMaster.getSoldto());
        traceMdmQrCode.setRtmOrder(speGyTraceSyncTraceMaster.getRtmorder());
        traceMdmQrCode.setOrderCode(speGyTraceSyncTraceMaster.getRtmorder());
        traceMdmQrCode.setRtmStatus(speGyTraceSyncTraceMaster.getStatus());
        traceMdmQrCodeMapper.updateById(traceMdmQrCode);
    }


    public void receiveData(String entityType, MultipartFile xmlFile) {
        try {
            if (org.apache.commons.lang.StringUtils.isNotBlank(entityType)) {
                //输出文件存储路径、文件名
                Date date = new Date();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String monthFolder = sdf.format(date);
                String filename = entityTypeMap.get(entityType.toLowerCase()) + monthFolder + "_" + UUID.randomUUID() + ".xml";
                String newfullpath = (getUploadPath() + filename).trim();
                //输出文件流
                OutputStream bos = null;// 用于存储待上传文件的输出流
                bos = new FileOutputStream(newfullpath);
                InputStream inputStream = xmlFile.getInputStream();
                write(inputStream, bos);
                log.info("------### write data file success entityType:" + entityType + "|" + newfullpath);

                xmlParserHandler.parserdata(entityType, newfullpath, "");
                File file = new File(newfullpath);
                if (file.exists()) {
                    file.delete();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.info(e.getMessage());
        }
    }

    /**
     * 创建上传文件夹
     *
     * @param
     * @return
     */
    public String getUploadPath() {
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String monthFolder = sdf.format(date).substring(0, 7);
        String uploadpath = null;
        String hxdWebRoot = this.getClass().getResource("/").getPath();
        int lastsepindex = hxdWebRoot.lastIndexOf("/");
        if (lastsepindex == (hxdWebRoot.length() - 1)) {
            uploadpath = hxdWebRoot.substring(0, lastsepindex);//去掉最右边的目录分隔符
            lastsepindex = uploadpath.lastIndexOf("/");//继续寻找最后一个目录分隔符
        }
        uploadpath = uploadpath.substring(0, lastsepindex);
        String filepath = "dataSync" + File.separator + monthFolder + File.separator;
        File f = new File(filepath);// 此目录的文件对象
        if (!f.exists()) {
            log.info("getUploadPath mkdirs");
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return filepath;
    }

    public static long write(InputStream is, OutputStream os) throws IOException {
        int read = 0;
        long total = 0;
        byte[] buff = new byte[1024 * 8];
        while (read != -1) {
            read = is.read(buff, 0, buff.length);
            if (read > 0) {
                os.write(buff, 0, read);
                os.flush();
                total += read;
            }
        }
        return total;
    }


    @Override
    public ResponseResult getSapDnCodeListToSP(GetDnCodeListDto getDnCodeListDto) {
        log.info("TraceMdmQrCodeServiceImpl-getSapDnCodeListToSP 请求： " + getDnCodeListDto);

        //删转库单，根据发货单号获取列表，新增入参正则校验，传入的发货单号只能是数字格式（防止请求SAP时SAP解析异常）
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(getDnCodeListDto.getDnCode());
        if(StringUtils.isBlank(getDnCodeListDto.getDnCode()) || !matcher.matches()){
            log.info("==####删转库单，根据发货单号获取列表，您输入的发货单号格式不正确，请重新输入！doNumber:{}",getDnCodeListDto.getDnCode());
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2133);
        }

       /* //校验发货单第二次则提示已经转过库
        List<TraceTrans> transListDb = traceTransService.list(
                Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getGyDoNumber, getDnCodeListDto.getDnCode())
                .eq(TraceTrans::getCustType,Constant.USER_TYPE.SUER_SP)
                .eq(TraceTrans::getTransType,Constant.TRANSTYPE.SPOUT)
                .eq(TraceTrans::getLinkType,Constant.LINKTYPE.SPTOSP));
        if(!CollectionUtils.isEmpty(transListDb)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2114);
        }*/
        Map<String, Object> ResponseMap = new HashMap<>();
        long startTime = System.currentTimeMillis();
        List<GetSapDnCodeListVo> getSapDnCodeListVoList = new ArrayList<>();
        JSONArray jsonArray = new JSONArray();
        List<String> skuList = new ArrayList<>();
        List<ScanDataVo> sapDnCodeList = this.traceTransService.getSapDnCodeList(getDnCodeListDto, Constant.USER_TYPE.SUER_SP, Constant.TRANSTYPE.SPOUT);
        log.info("=================getSapDnCodeListToSP--------sapDnCodeList 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
        Map<String, Object> todoInfo = new HashMap<>();
        todoInfo.put("SAP_DO_NO", getDnCodeListDto.getDnCode());
        todoInfo.put("GL", webServerGl);
        String makeXml = WebServerUtil.getMakeXml(todoInfo);
        log.info("=================getSapDnCodeListToSP=====getWebserver-------- 请求路径 webServerUrl " + webServerUrl);
        // log.info("=================getSapDnCodeListToSP======getWebserver-------- 请求账号密码 " + "userName: " + webServerUserName + " passWord: " + webServerPassWord);
        JSONObject jsonBean = WebServerUtil.getWebserver(webServerUrl, webServerUserName, webServerPassWord, makeXml);
        log.info("=================getSapDnCodeListToSP--------jsonBean 返回数据 " + jsonBean);
        log.info("=================getSapDnCodeListToSP--------getWebserver 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (!jsonBean.get("responseCode").equals(BusinessCode.CODE_200)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2031);
        }
        JSONObject cn = jsonBean.getJSONObject("MT_Delivery_Query_Response_RTM_CN");
        Object line = cn.get("Line");
        String shipto = String.valueOf(cn.get("SHIPTO"));
        if (line instanceof JSONArray) {
            jsonArray = (JSONArray) line;
        } else {
            JSONObject line1 = (JSONObject) line;
            if (line1.get("SAP_MATERIAL").toString().equalsIgnoreCase("ERROR")) {
                log.error("TraceMdmQrCodeServiceImpl-getSapDnCodeListToSP-getSapDnCodeList ERROR" + line1.get("SAP_DESC").toString());
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2013);
            }
            jsonArray.add(line1);
        }
        if (jsonArray.isEmpty()) {
            log.error("TraceMdmQrCodeServiceImpl-getSapDnCodeListToSP-getSapDnCodeList jsonArray is null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2013);
        }
        jsonArray.forEach(js -> {
            GetSapDnCodeListVo getSapDnCodeListVo = new GetSapDnCodeListVo();
            JSONObject js1 = (JSONObject) js;
            String sap_material = js1.get("SAP_MATERIAL").toString();
            //sku名称
            getSapDnCodeListVo.setSkuName(js1.get("SAP_DESC").toString());
            //sku总数量
            String str = js1.get("QTY").toString();
            String skuNum = str.substring(0, str.indexOf("."));
            //skuCode
            getSapDnCodeListVo.setSkuCode(sap_material);
            //sku当前数量
            getSapDnCodeListVo.setSkuNums("");
            //sku总数量
            if (skuList.contains(sap_material)) {
                getSapDnCodeListVoList.stream().filter(item -> item.getSkuCode().equals(sap_material)).forEach(x -> {
                    String skuNum1 = x.getSkuNum();
                    Integer integer1 = Integer.valueOf(skuNum1);
                    Integer integer2 = Integer.valueOf(skuNum);
                    x.setSkuNum((integer1 += integer2).toString());
                });
            } else {
                getSapDnCodeListVo.setSkuNum(skuNum);
            }
            if (!sapDnCodeList.isEmpty()) {
                sapDnCodeList.forEach(x -> {
                    ScanDataVo x1 = (ScanDataVo) x;
                    if (x1.getSkuCode().equals(sap_material)) {
                        //sku当前数量
                        getSapDnCodeListVo.setSkuNums(x1.getSkuNum());
                    }
                });
            }
            if (!skuList.contains(sap_material)) {
                getSapDnCodeListVoList.add(getSapDnCodeListVo);
                skuList.add(sap_material);
            }
        });
        getSapDnCodeListVoList.forEach(x -> {
            x.setOrder(0);
            if (x.getSkuNum().equals(x.getSkuNums())) {
                x.setOrder(1);
            }
        });
        //skuCode有历史扫码记录带出对应的qrCode和brCode
        if (!sapDnCodeList.isEmpty()) {
            QueryWrapper ttQw = new QueryWrapper();
            ttQw.in("sku_code", skuList);
            ttQw.eq("gy_do_number", getDnCodeListDto.getDnCode());
            ttQw.eq("cust_type", Constant.USER_TYPE.SUER_SP);
            ttQw.eq("trans_type", Constant.TRANSTYPE.SPOUT);
            List<TraceTrans> list = this.traceTransService.list(ttQw);
            Map<String, List<TraceTrans>> traceTransMap = list.stream().distinct().collect(Collectors.groupingBy(TraceTrans::getSkuCode));
            if (!traceTransMap.isEmpty()) {
                getSapDnCodeListVoList.forEach(item -> {
                    List<TraceTrans> traceTrans = traceTransMap.get(item.getSkuCode());
                    List<QrCodeVo> qVolist = new ArrayList<>();
                    if (!Objects.isNull(traceTrans)) {
                        traceTrans.forEach(x -> {
                            TraceTrans x1 = x;
                            QrCodeVo qVo = new QrCodeVo();
                            qVo.setBarCode(x1.getBeadBarcode());
                            qVo.setQrCode(x1.getQrCode());
                            qVolist.add(qVo);
                            item.setList(qVolist);
                        });
                    }
                });
            }
        }
        List<GetSapDnCodeListVo> getSapDnCodeListVoList_ = getSapDnCodeListVoList.stream().sorted(Comparator.comparing(GetSapDnCodeListVo::getOrder).thenComparing(Comparator.comparing(GetSapDnCodeListVo::getSkuCode))).collect(Collectors.toList());
        // 加载缓存信息
        if (loadSpOrCdcCacheList(getDnCodeListDto, getSapDnCodeListVoList_, Constant.USER_TYPE.SUER_SP)) {
            return ResponseResult.error("缓存异常");
        }
        ResponseMap.put("list", getSapDnCodeListVoList_);

        //校验发货单第二次（完全扫完的发货单数量和转库完成的数量保持一致）则提示已经转过库
        if (!CollectionUtils.isEmpty(getSapDnCodeListVoList_)) {
            int sapSum = 0;
            //计算发货单总数量
            for (GetSapDnCodeListVo getSapDnCodeListVo : getSapDnCodeListVoList_) {
                Integer skuNum = StringUtils.isBlank(getSapDnCodeListVo.getSkuNum()) ? 0 : Integer.valueOf(getSapDnCodeListVo.getSkuNum());
                sapSum = sapSum + skuNum;
            }
            int spoutCount = traceTransService.count(
                    Wrappers.<TraceTrans>lambdaQuery()
                            .eq(TraceTrans::getGyDoNumber, getDnCodeListDto.getDnCode())
                            .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP)
                            .eq(TraceTrans::getTransType, Constant.TRANSTYPE.SPOUT)
                            .eq(TraceTrans::getLinkType, Constant.LINKTYPE.SPTOSP));
            if (spoutCount > 0 && spoutCount >= sapSum) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2114);
            }
        }
        //查询订单对应sp信息
        ResponseResult customerInfoByRtmPlant = this.userInfoService.getCustomerInfoByRtmPlant(shipto);
        if (!customerInfoByRtmPlant.getCode().equals(BusinessCode.CODE_OK)) {
            return customerInfoByRtmPlant;
        }
        if (Objects.isNull(customerInfoByRtmPlant.getData())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2072);
        }
        CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByRtmPlant.getData()), CustomerInfo.class);
        ResponseMap.put("sapCode", customerInfo.getCustCode());
        ResponseMap.put("sapName", customerInfo.getCustName());
        ResponseMap.put("sapType", customerInfo.getCustType());
        log.info("=================getSapDnCodeListToSP 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
        return new ResponseResult(ResponseMap);
    }

    /**
     * 加载转库或者cdc扫描的信息
     *
     * @param getDnCodeListDto
     * @param getSapDnCodeListVoList_
     * @return
     */
    private boolean loadSpOrCdcCacheList(GetDnCodeListDto getDnCodeListDto, List<GetSapDnCodeListVo> getSapDnCodeListVoList_, String custType) {
        //根据订单号查询出扫描的记录信息
        log.info("通过货单号查询缓存信息传入的参数为：{}", getDnCodeListDto);
        List<TraceTrans> cacheTraceTransList = traceTransService.list(Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getGyDoNumber, getDnCodeListDto.getDnCode())
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                .eq(TraceTrans::getCustType, custType)
                .orderByDesc(TraceTrans::getTransId));
        log.info("通过货单号查询缓存信息获取的记录信息为：{}", custType);
        if (!com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isEmpty(cacheTraceTransList)) {
            List<CheckInAndOutVo> qrCodeList = new ArrayList<>();
            for (TraceTrans trans : cacheTraceTransList) {
                CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
                checkInAndOutVo.setQrCode(trans.getQrCode());
                checkInAndOutVo.setBarCode(trans.getBeadBarcode());
                checkInAndOutVo.setSkuCode(trans.getSkuCode());
                //二维码和条形码数据加载
                TraceMdmProduct traceMdmProduct = iTraceMdmProductService.getOne(Wrappers.<TraceMdmProduct>lambdaQuery().eq(TraceMdmProduct::getProdCode, trans.getSkuCode()));
                if (traceMdmProduct == null) {
                    return true;
                }
                checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
                //if (saveQrcodeComlate(trans, checkInAndOutVo)) return true;
                //先从hash表中取值，有则返回路径无则查标签表
                TraceMdmQrCodeHash traceMdmQrCodeHash = iTraceMdmQrCodeHashService.getOne(Wrappers.<TraceMdmQrCodeHash>lambdaQuery().eq(TraceMdmQrCodeHash::getQrCode, trans.getQrCode()));
                if (traceMdmQrCodeHash != null) {
                    checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
                } else {
                    LambdaQueryWrapper<TraceLableQrcode> traceLableQrcodeQueryWrapper = new LambdaQueryWrapper<>();
                    traceLableQrcodeQueryWrapper.eq(TraceLableQrcode::getInterceptQrCode, trans.getQrCode());
                    traceLableQrcodeQueryWrapper.orderByDesc(Base::getId);
                    List<TraceLableQrcode> traceLableQrcodeList = traceLableQrcodeService.list(traceLableQrcodeQueryWrapper);
                    if (!org.springframework.util.CollectionUtils.isEmpty(traceLableQrcodeList)) {
                        TraceLableQrcode traceLableQrcode = traceLableQrcodeList.get(0);
                        checkInAndOutVo.setCompletelyQrCode(traceLableQrcode.getQrCode());
                    } else {
                        return true;
                    }
                }
                checkInAndOutVo.setTransId(trans.getTransId());
                qrCodeList.add(checkInAndOutVo);
            }
            //ResponseMap.put("qrListCache",qrCodeList);
            //若出库完则不再加载缓存信息
            for (GetSapDnCodeListVo getSapDnCodeListVo : getSapDnCodeListVoList_) {
                //订单不是1的则是没有扫完因此需要进行计算（之前已确认的和缓存中的）
                String prodCode = getSapDnCodeListVo.getSkuCode();
                if (getSapDnCodeListVo.getOrder() != 1) {
                    long drawCount = cacheTraceTransList.stream().filter(cache -> Objects.equals(cache.getSkuCode(), prodCode)).distinct().count();
                    Long allSkuNums = StringUtils.isBlank(getSapDnCodeListVo.getSkuNums()) ? drawCount : Long.valueOf(getSapDnCodeListVo.getSkuNums()) + drawCount;
                    getSapDnCodeListVo.setSkuNums(allSkuNums.toString());
                }
                //添加缓存全量数据(并降序排序)
                List<CheckInAndOutVo> qrcodeCacheList = qrCodeList.stream().filter(qr -> Objects.equals(qr.getSkuCode(), getSapDnCodeListVo.getSkuCode()))
                        .sorted(Comparator.comparing(CheckInAndOutVo::getTransId, Comparator.reverseOrder()))
                        .collect(Collectors.toList());
                // 判断总数超过总数则进行删除（删除多余数据）
                deletemoreCacheData(getSapDnCodeListVo, qrcodeCacheList);
                getSapDnCodeListVo.setCacheList(qrcodeCacheList);
            }
        } else {
            //集合中返回空数据
            List<CheckInAndOutVo> qrCodeList = new ArrayList<>();
            for (GetSapDnCodeListVo getSapDnCodeListVo : getSapDnCodeListVoList_) {
                //添加缓存全量数据
                getSapDnCodeListVo.setCacheList(qrCodeList);
            }
        }
        return false;
    }

    /**
     * 删除缓存数据
     *
     * @param getSapDnCodeListVo
     * @param qrcodeCacheList
     */
    private void deletemoreCacheData(GetSapDnCodeListVo getSapDnCodeListVo, List<CheckInAndOutVo> qrcodeCacheList) {
        // 总数
        Integer skuNum = StringUtils.isNotBlank(getSapDnCodeListVo.getSkuNum()) ? Integer.valueOf(getSapDnCodeListVo.getSkuNum()) : 0;
        // 已扫
        Integer skuNums = StringUtils.isNotBlank(getSapDnCodeListVo.getSkuNums()) ? Integer.valueOf(getSapDnCodeListVo.getSkuNums()) : 0;
        if (skuNums > skuNum) {
            //超额数据
            int moreNum = skuNums - skuNum;
            if (!CollectionUtils.isEmpty(qrcodeCacheList) && moreNum <= qrcodeCacheList.size()) {
                //降序排序的因此移除0到多余的数据
                for (int i = 0; i < moreNum; i++) {
                    if (!CollectionUtils.isEmpty(qrcodeCacheList)) {
                        CheckInAndOutVo deleteTransIdObject = qrcodeCacheList.get(0);
                        traceTransMapper.deleteById(deleteTransIdObject.getTransId());
                        qrcodeCacheList.remove(0);
                    }

                }
                getSapDnCodeListVo.setSkuNums(getSapDnCodeListVo.getSkuNum());
            }
        }
    }

    /**
     * 保存全量二维码信息信息
     *
     * @param trans
     * @param checkInAndOutVo
     * @return
     */
    private boolean saveQrcodeComlate(TraceTrans trans, CheckInAndOutVo checkInAndOutVo) {
        LambdaQueryWrapper<TraceLableQrcode> traceLableQrcodeQueryWrapper = new LambdaQueryWrapper<>();
        traceLableQrcodeQueryWrapper.eq(TraceLableQrcode::getInterceptQrCode, trans.getQrCode());
        traceLableQrcodeQueryWrapper.orderByDesc(Base::getId);
        List<TraceLableQrcode> traceLableQrcodeList = traceLableQrcodeService.list(traceLableQrcodeQueryWrapper);
        if (!CollectionUtils.isEmpty(traceLableQrcodeList)) {
            TraceLableQrcode traceLableQrcode = traceLableQrcodeList.get(0);
            checkInAndOutVo.setCompletelyQrCode(traceLableQrcode.getQrCode());
        } else {
            log.info("查询缓存中的全量二维码信息在标签中查询不到，在hash表中查，且二位码为：{}", trans.getQrCode());
            TraceMdmQrCodeHash traceMdmQrCodeHash = iTraceMdmQrCodeHashService.getOne(Wrappers.<TraceMdmQrCodeHash>lambdaQuery().eq(TraceMdmQrCodeHash::getQrCode, trans.getQrCode()));
            if (traceMdmQrCodeHash == null) {
                return true;
            }
            checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
        }
        return false;
    }

    @Override
    public void syncDataNumEmail() {
        Date endDate = new Date();
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat cf = new SimpleDateFormat("yyyyMMdd");
        String endTime1 = cf.format(endDate);
        endTime1 = endTime1 + "000000";
        String endTime = df.format(endDate);
        Calendar ca = Calendar.getInstance();//得到一个Calendar的实例
        ca.setTime(endDate); //设置时间为当前时间
        ca.add(Calendar.DATE, -1);
        Date startDate = ca.getTime();
        String startTime = df.format(startDate);
        String startTime1 = cf.format(startDate);
        startTime1 = startTime1 + "000000";
        Integer masterNum = speGyTraceSyncTraceMasterMapper.getSyncNumByDate(startTime1, endTime1);
        Integer recNum = speGyTraceSyncQrcodeRecMapper.getSyncNumByDate(startTime, endTime);
        Integer impBarcodeNum = traceProdMaterialMapper.getImpSyncNumByDate(startTime, endTime);
        Integer domBarcodeNum = traceProdMaterialMapper.getDomSyncNumByDate(startTime, endTime);
        SendEmailDto sendEmailDto = new SendEmailDto();
        sendEmailDto.setMessageToUser(emailUser);
        sendEmailDto.setMessageTitle(Constant.SYNCNUMTITLE);
        sendEmailDto.setMessageContent(startTime + " TraceMaster data is synchronized：" + masterNum + ",QrcodeRec data is synchronized：" + recNum + ",TraceProdMaterial import tyre data synchronized：" + impBarcodeNum + ",TraceProdMaterial domestic tire data synchronized：" + domBarcodeNum + "！");
        log.info("---------开始发送同步数据数量邮件");
        emailService.sendEmailMessages(sendEmailDto);
        log.info("---------成功发送同步数据数量邮件");
    }

    /**
     * @throws
     * @Description: SP发货SP确认接口
     * @author liuhaowen
     * @date 2021/11/24 15:51
     */
    @Override
    @Transactional
    public ResponseResult spConfirmOrder(SpConfirmToSpDto spConfirmToSpDto) throws JsonProcessingException {
        if (Objects.isNull(spConfirmToSpDto.getSpType())) {
            spConfirmToSpDto.setSpCode(Constant.USER_TYPE.SUER_SP);
        }
        List<String> qrCodeList = spConfirmToSpDto.getQrCodeList();
        if (qrCodeList.size() == 0) {
            return ResponseResult.error("请扫码后在确认！");
        }
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        User user = UserUtil.getUserData().getUser();
        String usetName = user.getCode();
        String userCustCode = infoBean.getCustCode();
        String userCustName = infoBean.getCustName();
        ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByCustCode(userCustCode);
        if (!customerInfoByCustCode.getCode().equals(BusinessCode.CODE_OK)) {
            return customerInfoByCustCode;
        }
        if (Objects.isNull(customerInfoByCustCode.getData())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2014);
        }
        CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByCustCode.getData()), CustomerInfo.class);
        if (!customerInfo.getCustType().equals(Constant.USER_TYPE.SUER_SP)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2017);
        }
        //扫码枪校验仓库是否属于当前登录人(并获取仓库名称)
        String factoryName = null;
        //查询仓库id是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(spConfirmToSpDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }
        //查询仓库名称
        BaseCustomerGps baseCustomerGps = (BaseCustomerGps) gpsBean.getData();
        if (baseCustomerGps != null) {
            factoryName = baseCustomerGps.getFactoryName();
        }


        List<String> qrCodeDataList = new ArrayList<String>();
        for (String s : qrCodeList) {
            String[] qrCodeArray = s.split("=");
            String qrString = qrCodeArray[1];
            String[] qrDataArray = qrString.split("!");
            String qrCode = qrDataArray[3];
            // 判断长度是否是5位
            if (qrDataArray.length != 5) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1007, Constant.MESSAGE.CODE_2012);
            }
            qrCodeDataList.add(qrCode);
        }
        log.info("==####服务商转库操作-断点日志，qrCodeDataList:{},spType:{}",JsonUtil.toJSONString(qrCodeDataList),spConfirmToSpDto.getSpType());
        //服务商转库新增校验 提交时判断是否更改发货单号
        if(!CollectionUtils.isEmpty(qrCodeDataList) && Constant.USER_TYPE.USER_CDC.equals(spConfirmToSpDto.getSpType())){
            QueryWrapper<TraceTrans> transQueryWrapper = new QueryWrapper<TraceTrans>();
            transQueryWrapper.eq("qr_code", qrCodeDataList.get(0));
            transQueryWrapper.eq("is_deleted",Constant.IS_DELETED.NOT_DELETED);
            transQueryWrapper.eq("trans_type",Constant.TRANSTYPE.DRAFT);
            transQueryWrapper.eq("link_type",Constant.LINKTYPE.SPTOSP);
            List<TraceTrans> transList = this.traceTransService.list(transQueryWrapper);
            log.info("==####服务商转库操作-断点日志，transList-size:{}",transList.size());
            if(!CollectionUtils.isEmpty(transList) && !spConfirmToSpDto.getDnCode().equalsIgnoreCase(transList.get(0).getGyDoNumber())){
                log.info("==####服务商转库操作，已采集轮胎发货单号:{},采集后提交的发货单号:{}",transList.get(0).getGyDoNumber(),spConfirmToSpDto.getDnCode());
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_1007, Constant.MESSAGE.CODE_6005);
            }
        }

        if(!CollectionUtils.isEmpty(qrCodeDataList)){
            log.info("==####服务商转库优化，list进行拆分，防止查询时sql参数超过maximum2100发生异常，二维码size:{}",qrCodeDataList.size());
            //逻辑优化，list进行拆分，防止查询时sql参数超过maximum2100发生异常
            List<List<String>> qrCodePartitionList = ListUtils.partition(qrCodeDataList, 1400);
            log.info("==####服务商转库优化，qrCodePartitionList-size:{}",qrCodePartitionList.size());
            for(List<String> partitionList : qrCodePartitionList){
                QueryWrapper<TraceMdmQrCode> ttQw = new QueryWrapper<TraceMdmQrCode>();
                ttQw.in("qr_code", partitionList);
                List<TraceMdmQrCode> traceMdmQrCodes = this.baseMapper.selectList(ttQw);
                for (TraceMdmQrCode traceMdmQrCode : traceMdmQrCodes) {
                    this.baseMapper.deleteById(traceMdmQrCode.getId());
                    if (Constant.USER_TYPE.SUER_SP.equals(spConfirmToSpDto.getSpType())) {
                        TraceMdmQrCode saveTraceMdmQrCode = new TraceMdmQrCode();
                        saveTraceMdmQrCode.setQrCode(traceMdmQrCode.getQrCode());
                        saveTraceMdmQrCode.setBeadBarcode(traceMdmQrCode.getBeadBarcode());
                        saveTraceMdmQrCode.setReplacementQrCode(traceMdmQrCode.getReplacementQrCode());
                        saveTraceMdmQrCode.setGyDoNumber(spConfirmToSpDto.getDnCode());
                        saveTraceMdmQrCode.setGroupingQrCode(null);
                        saveTraceMdmQrCode.setSapMaterialNumber(traceMdmQrCode.getSapMaterialNumber());
                        saveTraceMdmQrCode.setTimestamp(traceMdmQrCode.getTimestamp());
                        saveTraceMdmQrCode.setTimeZone(traceMdmQrCode.getTimeZone());
                        saveTraceMdmQrCode.setOrderCode(traceMdmQrCode.getOrderCode());
                        saveTraceMdmQrCode.setSpCode(traceMdmQrCode.getSpCode());
                        saveTraceMdmQrCode.setSpName(traceMdmQrCode.getSpName());
                        saveTraceMdmQrCode.setSource(Constant.SOURCE.SP_SHIP);
                        saveTraceMdmQrCode.setSkuCode(traceMdmQrCode.getSkuCode());
                        saveTraceMdmQrCode.setCreatedBy(usetName);
                        saveTraceMdmQrCode.setProductionWeek(traceMdmQrCode.getProductionWeek());
                        baseMapper.insert(saveTraceMdmQrCode);
                    } else {
                        //仓库同时添加qrcode主数据
                        saveCdcQrcode(spConfirmToSpDto, usetName, traceMdmQrCode);
                    }
                    //删除入库记录
                    QueryWrapper<TraceTrans> tQw = new QueryWrapper<TraceTrans>();
                    tQw.eq("qr_code", traceMdmQrCode.getQrCode());
                    //如果为发送cdc的把所有SP操作删除
                    if (Constant.USER_TYPE.SUER_SP.equals(spConfirmToSpDto.getSpType())) {
                        tQw.eq("cust_type", "SP");
                        //tQw.eq("trans_type","in");
                    }
                    List<TraceTrans> delectList = this.traceTransService.list(tQw);
                    if (!delectList.isEmpty()) {
                        for (TraceTrans one : delectList) {
                            this.traceTransService.removeById(one.getTransId());
                        }
                    }
                    //添加记录
                    TraceTrans traceTrans = new TraceTrans();
                    traceTrans.setQrCode(traceMdmQrCode.getQrCode());
                    // 经销商转仓库则转库记录的的名称为自己
                    if (Constant.USER_TYPE.SUER_SP.equals(spConfirmToSpDto.getSpType())) {
                        traceTrans.setSapCustno(spConfirmToSpDto.getSpCode());
                        traceTrans.setCustName(spConfirmToSpDto.getSpName());
                    } else {
                        traceTrans.setSapCustno(spConfirmToSpDto.getSpCode());
                        traceTrans.setCustName(userCustName);
                    }
                    traceTrans.setCustType(Constant.USER_TYPE.SUER_SP);
                    traceTrans.setTransType(Constant.TRANSTYPE.SPOUT);
                    traceTrans.setTimeStamp(DateUtil.getDate());
                    traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
                    traceTrans.setCreatedTime(new Date());
                    traceTrans.setCreatedBy(usetName);
                    traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                    traceTrans.setCustomerGpsId(spConfirmToSpDto.getCustomerGpsId());
                    traceTrans.setVersion(0);
                    traceTrans.setBeadBarcode(traceMdmQrCode.getBeadBarcode());
                    traceTrans.setGyDoNumber(spConfirmToSpDto.getDnCode());
                    traceTrans.setSkuCode(traceMdmQrCode.getSkuCode());
                    traceTrans.setLinkType(Constant.LINKTYPE.SPTOSP);
                    traceTransService.save(traceTrans);
                    //保存转库记录信息
                    SpoutTraceTrans spoutTraceTrans = BeanUtil.convert(traceTrans, SpoutTraceTrans.class);
                    spoutTraceTrans.setLinkType(6);
                    //dot赋值
                    spoutTraceTrans.setProductionWeek(traceMdmQrCode.getProductionWeek());
                    spoutTraceTrans.setCreateSp(customerInfo.getCustCode());
                    spoutTraceTrans.setCreateSpname(customerInfo.getCustName());
                    spoutTraceTrans.setCustomerGpsFactoryName(factoryName);
                    spoutTraceTrans.setCustomerGpsId(spConfirmToSpDto.getCustomerGpsId());
                    spoutTraceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                    spoutTraceTrans.setTransId(null);
                    iSpoutTraceTransService.save(spoutTraceTrans);
                }
                //确定后删除缓存数据
                traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery()
                        .in(TraceTrans::getQrCode, partitionList)
                        .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                        .eq(TraceTrans::getLinkType, Constant.LINKTYPE.SPTOSP)
                        .eq(TraceTrans::getGyDoNumber, spConfirmToSpDto.getDnCode()));
            }
        }

        return ResponseResult.seccess();
    }

    /**
     * 保存cdcQrcode 数据信息
     *
     * @param spConfirmToSpDto
     * @param usetName
     * @param traceMdmQrCode
     */
    private void saveCdcQrcode(SpConfirmToSpDto spConfirmToSpDto, String usetName, TraceMdmQrCode traceMdmQrCode) {
        TraceMdmQrCode saveTraceMdmQrCode = new TraceMdmQrCode();
        saveTraceMdmQrCode.setQrCode(traceMdmQrCode.getQrCode());
        saveTraceMdmQrCode.setBeadBarcode(traceMdmQrCode.getBeadBarcode());
        saveTraceMdmQrCode.setReplacementQrCode(traceMdmQrCode.getReplacementQrCode());
        saveTraceMdmQrCode.setGyDoNumber(spConfirmToSpDto.getDnCode());
        saveTraceMdmQrCode.setGroupingQrCode(spConfirmToSpDto.getDnCode());
        saveTraceMdmQrCode.setSapMaterialNumber(traceMdmQrCode.getSapMaterialNumber());
        saveTraceMdmQrCode.setTimestamp(traceMdmQrCode.getTimestamp());
        saveTraceMdmQrCode.setTimeZone(traceMdmQrCode.getTimeZone());
        saveTraceMdmQrCode.setOrderCode(traceMdmQrCode.getOrderCode());
        // 服务商既是仓库
        saveTraceMdmQrCode.setSpCode(spConfirmToSpDto.getSpCode());
        // 服务商既是仓库
        saveTraceMdmQrCode.setSpName(spConfirmToSpDto.getSpName());
        saveTraceMdmQrCode.setSource(Constant.SOURCE.WAREHOUSE_LINK);
        saveTraceMdmQrCode.setSkuCode(traceMdmQrCode.getSkuCode());
        saveTraceMdmQrCode.setCreatedBy(usetName);
        saveTraceMdmQrCode.setProductionWeek(traceMdmQrCode.getProductionWeek());
        baseMapper.insert(saveTraceMdmQrCode);
    }

    @Override
    public ResponseResult saveCdcBindingTrans(GetBindingQrCodeDto getBindingTransDto, String custType) throws JsonProcessingException {
        User user = UserUtil.getUserData().getUser();
        String usetName = user.getCode();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustName = infoBean.getCustName();
        String userCustCode = infoBean.getCustCode();
        Map<String, String> map = new HashMap<>();
        if (getBindingTransDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        //校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.getFilter(getBindingTransDto.getList());
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //校验当前登录人
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, custType, userCustName);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(getBindingTransDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }
        List<TraceMdmQrCode> traceMdmQrCodeList = new ArrayList<>();
        List<TraceTrans> traceTransList = new ArrayList();
        getBindingTransDto.getList().stream().forEach(x -> {
            map.put(x.getQrCode(), x.getBarCode());
        });
        ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.YES, Constant.COMPLETEFLAG.COMPLETEFLAGNO, Constant.TRANSTYPE.BINDING);
        if (!checkInAndOut1.isResult()) {
            return checkInAndOut1;
        }
        List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
        checkInAndOutVoList.forEach(x -> {
            //绑定关系表
            TraceMdmQrCode traceMdmQrCode = new TraceMdmQrCode();
            traceMdmQrCode.setBeadBarcode(x.getBarCode());
            traceMdmQrCode.setQrCode(x.getQrCode());
            traceMdmQrCode.setReplacementQrCode(x.getQrCode());
            // traceMdmQrCode.setGyDoNumber(getBindingTransDto.getDnCode());
            traceMdmQrCode.setTimestamp(String.valueOf(new Date().getTime()));
//            traceMdmQrCode.setSpCode(getBindingTransDto.getSpCode());
//            traceMdmQrCode.setSpName(getBindingTransDto.getSpName());
            traceMdmQrCode.setSource(Constant.SOURCE.WAREHOUSE_LINK);
            traceMdmQrCode.setCreatedBy(usetName);
            traceMdmQrCode.setSkuCode(x.getSkuCode());
            traceMdmQrCode.setSapMaterialNumber(x.getSkuCode());
            //添加记录
            TraceTrans traceTrans = new TraceTrans();
            traceTrans.setQrCode(x.getQrCode());
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setCustName(userCustName);
            traceTrans.setCustType(custType);
            traceTrans.setTransType(Constant.TRANSTYPE.BINDING);
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setCreatedBy(usetName);
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTrans.setCustomerGpsId(getBindingTransDto.getCustomerGpsId());
            traceTrans.setVersion(0);
            traceTrans.setBeadBarcode(x.getBarCode());
            traceTrans.setGyDoNumber(getBindingTransDto.getDnCode());
            traceTrans.setSkuCode(x.getSkuCode());
            traceTrans.setLinkType(Constant.LINKTYPE.CDCBINDINGLINK);
            //绑定关系集合
            traceMdmQrCodeList.add(traceMdmQrCode);
            //添加记录集合
            traceTransList.add(traceTrans);
        });
        List<String> qrcodeList = traceMdmQrCodeList.stream().map(x -> x.getQrCode()).collect(Collectors.toList());
        List<String> barcodeList = traceMdmQrCodeList.stream().map(x -> x.getBeadBarcode()).collect(Collectors.toList());
        //批量查询brCode/qrCode历史绑定关系
//        List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.baseMapper.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
        //为解决查询时sql参数大于2100报错问题，暂时进行分开查询（qrcode、barcode）
        List<TraceMdmQrCode> qrCodeListByQrCodeOrBrCode = this.getQrCodeListByQrCodeOrBrCode(qrcodeList, barcodeList);
        if (!qrCodeListByQrCodeOrBrCode.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2016, qrCodeListByQrCodeOrBrCode);
        }
        //绑定关系
        this.qrCodeInsertBatch(traceMdmQrCodeList);
        //添加记录
        this.traceTransService.insertBatch(traceTransList);
        return new ResponseResult();
    }

    @Override
    public ResponseResult getCdcDataStatistics(CdcDataStatisticsDto cdcdataStatisticsDto, String pageType) throws JsonProcessingException {
        long startTime = System.currentTimeMillis();
        GetCdcDataStatisticsVo getCdcDataStatisticsVo = new GetCdcDataStatisticsVo();
        Integer offset = null;
        Integer size = null;
        String spCodeList = null;
        UserUtilVo userData = UserUtil.getUserData();
        User user = userData.getUser();
        if (!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())) {
            spCodeList = TypeUtil.listToString(userData.getUserDataPermission());
        }
        List<String> userCodeList = new ArrayList<>();
        if (Constant.USER_TYPE.USER_CDC.equalsIgnoreCase(user.getType())) {
            ResponseResult userByCustId = userInfoService.getUserByCustId(user.getCustId());
            List<User> list = JSON.parseArray(JSON.toJSONString(userByCustId.getData()), User.class);

            if (list != null) {
                list.stream().forEach(data -> {
                            userCodeList.add(data.getCode());
                        }
                );
            }

            spCodeList = TypeUtil.listToString(userCodeList);
        }
        log.info("=================getCdcDataStatistics======getCdcDataStatisticsCount star Total " + (System.currentTimeMillis() - startTime) + " ms");
        log.info("==####断点日志-getCdcDataStatistics，cdcdataStatisticsDto:{},spCodeList:{},userType:{}", com.winchannel.traceability.commons.util.JsonUtil.toJSONString(cdcdataStatisticsDto),com.winchannel.traceability.commons.util.JsonUtil.toJSONString(spCodeList),user.getType());
        Integer integer = baseMapper.getCdcDataStatisticsCount(cdcdataStatisticsDto, spCodeList, user.getType());
        log.info("=================getCdcDataStatistics======getCdcDataStatisticsCount end Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (Constant.PAGETYPE.PAGETYPE_YES.equalsIgnoreCase(pageType)) {
            offset = (cdcdataStatisticsDto.getPageNum() - 1) * cdcdataStatisticsDto.getPageSize();
            size = cdcdataStatisticsDto.getPageSize();
            //总页数
            Integer totalPage = (integer + size - 1) / size;
            getCdcDataStatisticsVo.setPages(totalPage);
        }
        log.info("=================getCdcDataStatistics======getCdcDataStatistics star Total " + (System.currentTimeMillis() - startTime) + " ms");
        List<CdcDataStatisticsVo> list = baseMapper.getCdcDataStatistics(cdcdataStatisticsDto, offset, size, spCodeList, user.getType());
        log.info("=================getCdcDataStatistics======getCdcDataStatistics end Total " + (System.currentTimeMillis() - startTime) + " ms");
        getCdcDataStatisticsVo.setPageNum(cdcdataStatisticsDto.getPageNum());
        getCdcDataStatisticsVo.setPageSize(cdcdataStatisticsDto.getPageSize());
        getCdcDataStatisticsVo.setTotal(integer);
        getCdcDataStatisticsVo.setList(list);
        getCdcDataStatisticsVo.setSize(list.size());
        log.info("=================getCdcDataStatistics======getCdcDataStatisticsVo end Total " + (System.currentTimeMillis() - startTime) + " ms");
        return new ResponseResult(getCdcDataStatisticsVo);
    }

    @Override
    public void downloadCdcDataStatistics(CdcDataStatisticsDto cdcDataStatisticsDto) throws JsonProcessingException {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<DataCdcStatisticsExport> exportList = new ArrayList<>();
        ResponseResult dataStatistics = this.getCdcDataStatistics(cdcDataStatisticsDto, Constant.PAGETYPE.PAGETYPE_NO);
        String fileName = "仓库数据统计" + "_" + format + ".xlsx";
        try {
            GetCdcDataStatisticsVo getCdcDataStatisticsVo = (GetCdcDataStatisticsVo) dataStatistics.getData();
            getCdcDataStatisticsVo.getList().stream().forEach(x -> {
                DataCdcStatisticsExport dataCdcStatisticsExport = new DataCdcStatisticsExport();
                BeanCopier copier = BeanCopier.create(CdcDataStatisticsVo.class, DataCdcStatisticsExport.class, false);
                copier.copy(x, dataCdcStatisticsExport, null);
                if("2".equalsIgnoreCase(x.getOrderType())){
                    dataCdcStatisticsExport.setOrderType("JD");
                } else if("5".equalsIgnoreCase(x.getOrderType())){
                    dataCdcStatisticsExport.setOrderType("JDPOP");
                } else{
                    dataCdcStatisticsExport.setOrderType("RTM");
                }
                exportList.add(dataCdcStatisticsExport);
            });
            log.info("=================downloadCdcDataStatistics====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), DataCdcStatisticsExport.class, exportList, fileName);
            log.info("=================downloadCdcDataStatistics======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
        } catch (IOException e) {
            log.error("TraceMdmQrCodeServiceImpl-downloadCdcDataStatistics error :" + e);
        }
    }

    @Override
    public void downloadSpDataStatistics(DataStatisticsDto dataStatisticsDto) throws JsonProcessingException {
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<DataSpStatisticsExport> exportList = new ArrayList<>();
        ResponseResult dataStatistics = this.getDataStatistics(dataStatisticsDto, Constant.PAGETYPE.PAGETYPE_NO);
        String fileName = "服务商数据统计" + "_" + format + ".xlsx";
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        try {
            GetDataStatisticsVo getDataStatisticsVo = (GetDataStatisticsVo) dataStatistics.getData();
            getDataStatisticsVo.getList().stream().forEach(x -> {
                DataSpStatisticsExport dataSpStatisticsExport = new DataSpStatisticsExport();
                BeanCopier copier = BeanCopier.create(DataStatisticsVo.class, DataSpStatisticsExport.class, false);
                copier.copy(x, dataSpStatisticsExport, null);
                try {
                    if (StringUtils.isNotBlank(dataSpStatisticsExport.getSpInboundTime())) {
                        dataSpStatisticsExport.setSpInboundTimeDate(df.format(df.parse(dataSpStatisticsExport.getSpInboundTime())));
                    }
                    if (StringUtils.isNotBlank(dataSpStatisticsExport.getSpOutboundTime())) {
                        dataSpStatisticsExport.setSpOutboundTimeDate(df.format(df.parse(dataSpStatisticsExport.getSpOutboundTime())));
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                exportList.add(dataSpStatisticsExport);
            });
            log.info("=================downloadSpDataStatistics====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), DataSpStatisticsExport.class, exportList, fileName);
            log.info("=================downloadSpDataStatistics======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
        } catch (IOException e) {
            log.error("TraceMdmQrCodeServiceImpl-downloadSpDataStatistics  error:" + e);
        }
    }

    @Override
    public ResponseResult scanQrCodeCache(ScanQrCodeCacheDto scanQrCodeCacheDto) throws Exception {
        log.info("保存缓存传入的参数为：{}", scanQrCodeCacheDto);
        // 判断校验返回的skucode和传值过来的skucode是否包含，不包含则不保存缓存
        String skuCode = scanQrCodeCacheDto.getSkuCode();
        List<String> skuCodeList = scanQrCodeCacheDto.getSkuCodeList();
        Assert.notEmpty(scanQrCodeCacheDto.getSkuCodeList(), "skuCodeList不能为空");
        if (StringUtils.isNotBlank(skuCode) && !CollectionUtils.isEmpty(skuCodeList)) {
            if (!skuCodeList.contains(skuCode)) {
                // 您扫的当前SKU条形码与发货单的SKU不匹配，请重新扫描。
                return ResponseResult.error("您扫的当前SKU条形码与发货单的SKU不匹配，请重新扫描。");
            }
        }
        User user = UserUtil.getUserData().getUser();
        String userCode = user.getCode();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        //缓存类型：1：仓库；2：服务商；3sp转库
        Integer cacheType = scanQrCodeCacheDto.getCacheType();
        if (cacheType == 1) {
            String dnCode = scanQrCodeCacheDto.getDnCode();
            Assert.notNull(dnCode, "发货单不能为空");
            String barCode = scanQrCodeCacheDto.getBarCode();
            //根据二维码数据进行校验查看是否已扫描，若扫则提示
            List<TraceTrans> traceTransDbList = traceTransService.list(Wrappers.<TraceTrans>lambdaQuery()
                    .eq(TraceTrans::getBeadBarcode, scanQrCodeCacheDto.getBarCode())
                    .eq(TraceTrans::getQrCode, scanQrCodeCacheDto.getQrCode())
                    .eq(TraceTrans::getCustType, Constant.USER_TYPE.USER_CDC)
                    .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                    .eq(TraceTrans::getSapCustno, userCustCode)
                    .eq(TraceTrans::getGyDoNumber, dnCode));
            if (!CollectionUtils.isEmpty(traceTransDbList)) {
                //直接返回成功
                return ResponseResult.seccess();
            }
            List<TraceProdMaterial> prodMaterialList = traceProdMaterialService.list(Wrappers.<TraceProdMaterial>lambdaQuery().eq(TraceProdMaterial::getTireSerialNo, barCode));
            if (CollectionUtils.isEmpty(prodMaterialList)) {
                return ResponseResult.error("条形码二维码数据不存在");
            }
            log.info("保存缓存信息执行");
            TraceTrans traceTrans = new TraceTrans();
            traceTrans.setQrCode(scanQrCodeCacheDto.getQrCode());
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setCustType(Constant.USER_TYPE.USER_CDC);
            traceTrans.setCustName(infoBean.getCustName());
            traceTrans.setTransType(Constant.TRANSTYPE.DRAFT);
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setCreatedBy(userCode);
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTrans.setCustomerGpsId(null);
            traceTrans.setVersion(0);
            traceTrans.setBeadBarcode(scanQrCodeCacheDto.getBarCode());
            traceTrans.setGyDoNumber(scanQrCodeCacheDto.getDnCode());
            //sku先通过传值，传值为空通过商品信息获取
            String materialNo = StringUtils.isNotBlank(scanQrCodeCacheDto.getSkuCode()) ? scanQrCodeCacheDto.getSkuCode() : prodMaterialList.get(0).getMaterialNo();
            traceTrans.setSkuCode(materialNo);
            traceTrans.setLinkType(Constant.LINKTYPE.DEFAULT);
            traceTransService.save(traceTrans);
        } else if (cacheType == 2) {
            String orderNo = scanQrCodeCacheDto.getOrderNo();
            Assert.notNull(orderNo, "订单号不能为空");
            List<TraceTrans> traceTransExistList = traceTransService.list(Wrappers.<TraceTrans>lambdaQuery()
                    .eq(TraceTrans::getBeadBarcode, scanQrCodeCacheDto.getBarCode())
                    .eq(TraceTrans::getQrCode, scanQrCodeCacheDto.getQrCode())
                    .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP)
                    .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                    .eq(TraceTrans::getSapCustno, userCustCode)
                    .eq(TraceTrans::getOrderNo, orderNo));
            if (!CollectionUtils.isEmpty(traceTransExistList)) {
                return ResponseResult.seccess();
            }
            //根据二维码数据进行校验查看是否入库，入库才能缓存
            List<TraceTrans> traceTransDbList = traceTransService.list(Wrappers.<TraceTrans>lambdaQuery()
                            .eq(TraceTrans::getBeadBarcode, scanQrCodeCacheDto.getBarCode())
                            .eq(TraceTrans::getQrCode, scanQrCodeCacheDto.getQrCode())
                            .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP)
                            .eq(TraceTrans::getTransType, Constant.TRANSTYPE.IN)
                    //.eq(TraceTrans::getSapCustno,userCustCode)
            );
            if (CollectionUtils.isEmpty(traceTransDbList)) {
                return ResponseResult.error("当前条码二维码未入库");
            }
            log.info("保存缓存信息执行");
            TraceTrans traceTransDb = traceTransDbList.get(0);
            TraceTrans traceTrans = new TraceTrans();
            BeanUtil.copyProperties(traceTransDb, traceTrans);
            //重新赋值特别属性
            traceTrans.setTransId(null);
            traceTrans.setTransType(Constant.TRANSTYPE.DRAFT);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setCreatedBy(userCode);
            traceTrans.setUpdatedTime(new Date());
            traceTrans.setUpdatedBy(userCode);
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setGyDoNumber(scanQrCodeCacheDto.getDnCode());
            traceTrans.setOrderNo(orderNo);
            String materialNo = StringUtils.isNotBlank(scanQrCodeCacheDto.getSkuCode()) ? scanQrCodeCacheDto.getSkuCode() : traceTrans.getSkuCode();
            //sku先通过传值，传值为空通过商品信息获取
            traceTrans.setSkuCode(materialNo);

            //根据服务商出库扫描传入的经纬度 获取仓库ID和仓库名称
            CaculateDistanceDto caculateDistanceDto = new CaculateDistanceDto();
            caculateDistanceDto.setGpsLat(scanQrCodeCacheDto.getGpsLat());
            caculateDistanceDto.setGpsLon(scanQrCodeCacheDto.getGpsLon());
            caculateDistanceDto.setCustCode(userCustCode);
            ResponseResult<CustomerGps> responseResult = this.userInfoService.getCustomerGpsByCustCode(caculateDistanceDto);
            log.info("==####服务商扫描出库保存缓存，二维码:{},条形码:{},gpsLon:{},gpsLat:{},userCustCode:{},查询到的仓库信息:{}",scanQrCodeCacheDto.getQrCode(),scanQrCodeCacheDto.getBarCode(),scanQrCodeCacheDto.getGpsLon(),scanQrCodeCacheDto.getGpsLat(),userCustCode,JsonUtil.toJSONString(responseResult));
            if(BusinessCode.CODE_NO == responseResult.getCode()){
                return ResponseResult.error(responseResult.getMsg());
            }
            CustomerGps customerGps = responseResult.getData();
            traceTrans.setCustomerGpsId(customerGps.getId());
            traceTrans.setCustomerGpsFactoryName(customerGps.getFactoryName());
            QueryWrapper deleteTraceTransQw = new QueryWrapper();
            deleteTraceTransQw.eq("qr_code", traceTrans.getQrCode());
            deleteTraceTransQw.eq("bead_barcode", traceTrans.getBeadBarcode());
            deleteTraceTransQw.eq("trans_type", Constant.TRANSTYPE.DRAFT);
            traceTransMapper.delete(deleteTraceTransQw);
            traceTransService.save(traceTrans);
        } else if (cacheType == 3) {
            //该字段进行区分
            String dnCode = scanQrCodeCacheDto.getDnCode();
            Assert.notNull(dnCode, "发货单不能为空");
            String barCode = scanQrCodeCacheDto.getBarCode();
            //根据二维码数据进行校验查看是否已扫描，若扫则提示
            List<TraceTrans> traceTransDbList = traceTransService.list(Wrappers.<TraceTrans>lambdaQuery()
                    .eq(TraceTrans::getBeadBarcode, scanQrCodeCacheDto.getBarCode())
                    .eq(TraceTrans::getQrCode, scanQrCodeCacheDto.getQrCode())
                    .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP)
                    .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                    .eq(TraceTrans::getSapCustno, userCustCode)
                    .eq(TraceTrans::getGyDoNumber, dnCode));
            if (!CollectionUtils.isEmpty(traceTransDbList)) {
                return ResponseResult.seccess();
            }
            List<TraceProdMaterial> prodMaterialList = traceProdMaterialService.list(Wrappers.<TraceProdMaterial>lambdaQuery().eq(TraceProdMaterial::getTireSerialNo, barCode));
            if (CollectionUtils.isEmpty(prodMaterialList)) {
                return ResponseResult.error("条形码二维码数据不存在");
            }
            log.info("保存缓存信息执行");
            TraceTrans traceTrans = new TraceTrans();
            traceTrans.setQrCode(scanQrCodeCacheDto.getQrCode());
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setCustType(Constant.USER_TYPE.SUER_SP);
            traceTrans.setCustName(infoBean.getCustName());
            traceTrans.setTransType(Constant.TRANSTYPE.DRAFT);
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setCreatedBy(userCode);
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTrans.setCustomerGpsId(null);
            traceTrans.setVersion(0);
            traceTrans.setBeadBarcode(scanQrCodeCacheDto.getBarCode());
            traceTrans.setGyDoNumber(scanQrCodeCacheDto.getDnCode());
            //sku先通过传值，传值为空通过商品信息获取
            String materialNo = StringUtils.isNotBlank(scanQrCodeCacheDto.getSkuCode()) ? scanQrCodeCacheDto.getSkuCode() : prodMaterialList.get(0).getMaterialNo();
            traceTrans.setSkuCode(materialNo);
            traceTrans.setLinkType(Constant.LINKTYPE.SPTOSP);
            QueryWrapper deleteTraceTransQw = new QueryWrapper();
            deleteTraceTransQw.eq("qr_code", traceTrans.getQrCode());
            deleteTraceTransQw.eq("bead_barcode", traceTrans.getBeadBarcode());
            deleteTraceTransQw.eq("trans_type", Constant.TRANSTYPE.DRAFT);
            traceTransMapper.delete(deleteTraceTransQw);
            traceTransService.save(traceTrans);
        } else {
            return ResponseResult.error("非法类型");
        }
        return ResponseResult.seccess();
    }

    @Override
    public ResponseResult cancelSingleOrderQueryQrOrBr(CancelOrderBaseDto cancelOrderBaseDto) throws Exception {
        String custCode = UserUtil.getCurrentUserData().getCustomerInfo().getCustCode();
        String barCode = cancelOrderBaseDto.getBarCode();
        String urlQrCode = cancelOrderBaseDto.getQrCode();
        String orderNo = cancelOrderBaseDto.getOrderNo();
        Assert.notNull(orderNo, "订单号不能为空");
        //String orderPrefix = orderNo.substring(0,1);
        //服务商取消订单根据条形码带出信息
        if (StringUtils.isNotBlank(barCode)) {
            log.info("TraceMdmQrCodeServiceImpl-cancelSingleOrderQueryQrOrBr-barCode: " + barCode);
            //判断如果是已扫的退单的数据提示不可操作
            List<TraceTrans> traceTransReturnList = traceTransMapper.selectList(Wrappers.<TraceTrans>lambdaQuery()
                    .eq(TraceTrans::getBeadBarcode, barCode)
                    .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP)
                    .and(qw -> {
                        qw.eq(TraceTrans::getTransType, Constant.TRANSTYPE.RETURN);
                        qw.or();
                        qw.eq(TraceTrans::getTransType, Constant.TRANSTYPE.RETURN_DRAFT);
                    }));
            if (!CollectionUtils.isEmpty(traceTransReturnList)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2121);
            }
            //返回vo
            CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
            QueryWrapper qrCodQueryWrapper = new QueryWrapper();
            qrCodQueryWrapper.eq("bead_barcode", barCode);
            qrCodQueryWrapper.orderByDesc("id");
            List<TraceMdmQrCode> traceMdmQrCodes = this.baseMapper.selectList(qrCodQueryWrapper);
            if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
            }
            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
            QueryWrapper productQueryWrapper = new QueryWrapper();
            productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
            TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
            //校验条形码是否存在
            if (Objects.isNull(traceMdmProduct)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2011);
            }
            //查看记录是否存在
            List<TraceTrans> traceTransOutList = this.getTraceTransListByBarcodeAndQrcode(traceMdmQrCode.getQrCode(), barCode, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
            if (traceTransOutList.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2092);
            }
            List<TraceTrans> traceTransInList = this.getTraceTransList(null, barCode, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_RETAILER);
            if (!traceTransInList.isEmpty()) {
                //如果是天猫门店单 则不进行判断
                if (StringUtils.isNotBlank(traceTransInList.get(0).getOrderNo()) && Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(traceTransInList.get(0).getOrderNo().substring(0, 1))) {
                    log.info("天猫订单门店确认收货亦可以逐条退款");
                } else {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2094);
                }
            }
            TraceTrans traceTrans = traceTransOutList.get(0);
            //检验出库人与当前登录人是否匹配
            if (!custCode.equalsIgnoreCase(traceTrans.getSapCustno())) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2100);
            }
            if (!Objects.equals(orderNo, traceTrans.getOrderNo())) {
                /*//标记此订单14天自动收货，同步到rtm系统中
                if(Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(orderPrefix)){
                    OrderStatusForm rtmtoparm2 = new OrderStatusForm();
                    rtmtoparm2.setChannel(1);
                    rtmtoparm2.setOrderNo(Arrays.asList(orderNo));
                    rtmtoparm2.setCancelDate(getcurrentDateStr());
                    rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESEVEN);
                    rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.true_received);
                    tailInteractiveService.toRtmTmOrder(rtmtoparm2);
                }*/
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2120);
            }
            checkInAndOutVo.setQrCode(traceMdmQrCode.getQrCode());
            checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
            checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
            checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
            //查询全量二维码信息
            QueryWrapper hashQueryWrapper = new QueryWrapper();
            hashQueryWrapper.eq("qr_code", traceMdmQrCode.getQrCode());
            TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
            checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
            return new ResponseResult(checkInAndOutVo);
        }
        log.info("TraceMdmQrCodeServiceImpl-cancelSingleOrderQueryQrOrBr-barCode: " + urlQrCode);
        //服务商取消订单根据二维码带出信息
        if (!UrlUtils.getCheckUrl(urlQrCode)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        String qrCode = UrlUtils.TruncateUrlPage(urlQrCode);
        //返回vo
        CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
        //开始校验二维码
        List<String> qrCodeList = Arrays.asList(qrCode.split("!"));
        if (qrCodeList.size() < 5) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2012);
        }
        //判断如果是已扫的退单的数据提示不可操作
        List<TraceTrans> traceTransReturnList = traceTransMapper.selectList(Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getQrCode, qrCodeList.get(3))
                .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP)
                .and(qw -> {
                    qw.eq(TraceTrans::getTransType, Constant.TRANSTYPE.RETURN);
                    qw.or();
                    qw.eq(TraceTrans::getTransType, Constant.TRANSTYPE.RETURN_DRAFT);
                }));
        if (!CollectionUtils.isEmpty(traceTransReturnList)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2121);
        }
        //版本+唯一二维码 查询当前hash数据是否存在
        QueryWrapper hashQueryWrapper = new QueryWrapper();
        hashQueryWrapper.eq("qr_code", qrCodeList.get(3));
        hashQueryWrapper.eq("version", qrCodeList.get(0));
        TraceMdmQrCodeHash traceMdmQrCodeHash = this.iTraceMdmQrCodeHashService.getOne(hashQueryWrapper);
        if (Objects.isNull(traceMdmQrCodeHash)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2008);
        }
        QueryWrapper qrCodQueryWrapper = new QueryWrapper();
        qrCodQueryWrapper.eq("qr_code", qrCodeList.get(3));
        qrCodQueryWrapper.orderByDesc("id");
        //校验Completed Flag（多活行时取最新）
        List<TraceMdmQrCode> traceMdmQrCodes = this.baseMapper.selectList(qrCodQueryWrapper);
        if (CollectionUtils.isEmpty(traceMdmQrCodes)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2037);
        }
        TraceMdmQrCode traceMdmQrCode = traceMdmQrCodes.get(0);
        QueryWrapper productQueryWrapper = new QueryWrapper();
        productQueryWrapper.in("prod_code", traceMdmQrCode.getSkuCode());
        TraceMdmProduct traceMdmProduct = this.iTraceMdmProductService.getOne(productQueryWrapper);
        //校验hash
        //hash值计算集合
        GetHashDto getHashDto = new GetHashDto();
        List<GetHashDto> getHashDtoList = new ArrayList<>();
        getHashDto.setVersion(qrCodeList.get(0));
        getHashDto.setSaleCountry(qrCodeList.get(2));
        getHashDto.setQrCode(qrCodeList.get(3));
        getHashDtoList.add(getHashDto);
        ResponseResult hash1 = this.checkInAndOutService.getHash(getHashDtoList);
        if (!hash1.isResult()) {
            return hash1;
        }
        Map<String, String> md5StrMap = (Map<String, String>) hash1.getData();
        String hash = traceMdmQrCodeHash.getHash().toUpperCase(Locale.ROOT);
        log.info("TraceMdmQrCodeServiceImpl-cancelSingleOrderQueryQrOrBr-hash: " + hash);
        /*if (StringUtils.isBlank(md5StrMap.get(hash))) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2010);
        }*/
        List<String> qrList = new ArrayList<>();
        qrList.add(qrCodeList.get(3));
        //查看记录是否存在
        List<TraceTrans> traceTransOutList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
        if (traceTransOutList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2093);
        }
        List<TraceTrans> traceTransInList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_RETAILER);
        if (!traceTransInList.isEmpty()) {
            //如果是天猫店名单 则不进行判断
            if (StringUtils.isNotBlank(traceTransInList.get(0).getOrderNo()) && Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(traceTransInList.get(0).getOrderNo().substring(0, 1))) {
                log.info("天猫订单门店确认收货亦可以逐条退款");
            } else {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2094);
            }
        }
        TraceTrans traceTrans = traceTransOutList.get(0);
        //检验出库人与当前登录人是否匹配
        if (!custCode.equalsIgnoreCase(traceTrans.getSapCustno())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2100);
        }
        if (!Objects.equals(orderNo, traceTrans.getOrderNo())) {
            /*//同步到rtm中
            if(Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(orderPrefix)){
                OrderStatusForm rtmtoparm2 = new OrderStatusForm();
                rtmtoparm2.setChannel(1);
                rtmtoparm2.setOrderNo(Arrays.asList( orderNo));
                rtmtoparm2.setCancelDate(getcurrentDateStr());
                rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPESEVEN);
                rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.true_received);
                tailInteractiveService.toRtm(rtmtoparm2);
            }*/
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2120);
        }
        checkInAndOutVo.setQrCode(qrCodeList.get(3));
        checkInAndOutVo.setBarCode(traceMdmQrCode.getBeadBarcode());
        checkInAndOutVo.setSkuCode(traceMdmQrCode.getSkuCode());
        checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
        //checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q=" + traceMdmQrCodeHash.getVersion() + "!" + "10" + "!" + traceMdmQrCodeHash.getSaleCountry() + "!" + traceMdmQrCodeHash.getQrCode() + "!" + traceMdmQrCodeHash.getHash());
        checkInAndOutVo.setCompletelyQrCode(urlQrCode);
        return new ResponseResult(checkInAndOutVo);
    }

    @Transactional
    public ResponseResult cancelSingleOrderSure(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto) throws JsonProcessingException {
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String usetName = UserUtil.getUserData().getUser().getCode();
        if (getSpCancellationOfOrderSingleDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        //校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.getFilter(getSpCancellationOfOrderSingleDto.getList());
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.SUER_SP, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(getSpCancellationOfOrderSingleDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }
        //查询仓库名称
        String factoryName = null;
        BaseCustomerGps baseCustomerGps = (BaseCustomerGps) gpsBean.getData();
        if (baseCustomerGps != null) {
            factoryName = baseCustomerGps.getFactoryName();
        }

        //批量校验
        Map<String, String> map = getSpCancellationOfOrderSingleDto.getList().stream().collect(Collectors.toMap(x -> x.getQrCode(), x -> x.getBarCode()));
        ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES, Constant.TRANSTYPE.OUT);
        if (!checkInAndOut1.isResult()) {
            return checkInAndOut1;
        }
        List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
        List<String> qrList = checkInAndOutVoList.stream().map(x -> x.getQrCode()).collect(Collectors.toList());
        List<TraceTrans> traceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_RETAILER);
        if (!traceTransList.isEmpty()) {
            //如果是天猫店名单 log.info("天猫订单门店确认收货亦可以逐条退款");
            int sign = 0;
            for (TraceTrans traceTrans : traceTransList) {
                String orderNoPrefix = traceTrans.getOrderNo().substring(0, 1);
                if (!Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(orderNoPrefix)) {
                    sign = 1;
                    break;
                } else {
                    sign = 2;
                }
            }
            if (sign == 1) {
                log.info("TraceMdmQrCodeServiceImpl-cancelSingleOrderSure-traceTransList.isEmpty(): is not null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2094);
            }
        }
        //查看记录是否存在
        List<TraceTrans> traceTransOutList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
        if (traceTransOutList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-cancelSingleOrderSure-TraceTransList.isEmpty(): is null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095);
        }
        List<TraceTrans> errorList = traceTransOutList.stream().filter(item -> !qrList.contains(item.getQrCode())).collect(Collectors.toList());
        if (!errorList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-cancelSingleOrderSure-errorList.isEmpty() is not null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095, errorList);
        }
        //校验条码是否属于该订单
        List<TraceTrans> errorCurrentOrderList = traceTransOutList.stream().filter(item -> !Objects.equals(item.getOrderNo(), getSpCancellationOfOrderSingleDto.getOrderNo())).collect(Collectors.toList());
        if (!errorCurrentOrderList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-cancelSingleOrderSure-errorList.isEmpty() is not null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2120, errorList);
        }
        // 查询订单出库的总数
        int outCount = traceTransService.count(Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.OUT)
                .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP)
                .eq(TraceTrans::getOrderNo, getSpCancellationOfOrderSingleDto.getOrderNo())
                .eq(TraceTrans::getSapCustno, userCustCode));
        //赋值退单的总数量
        getSpCancellationOfOrderSingleDto.setSkucodeSum(outCount);
        // 判断是否是天猫订单，天猫订单特殊处理，记录缓存扫描，非退单，当扫描的数量等于订单的数量时，更改订单的状态，同时通知rtm，并生成退单的数据，删除保存的扫码数据
        String orderSource = (getSpCancellationOfOrderSingleDto.getOrderNo().length() > 0
                && Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(getSpCancellationOfOrderSingleDto.getOrderNo().substring(0, 1))) ?
                Constant.RTMORDER_SOURCE.TM : Constant.RTMORDER_SOURCE.GY;
        final String customerGpsFactoryName = factoryName;
        if (Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(orderSource)) {
            // 天猫订单特殊处理
            checkInAndOutVoList.forEach(x -> {
                QueryWrapper traceTransQueryWrapper = new QueryWrapper();
                traceTransQueryWrapper.eq("qr_code", x.getQrCode());
                traceTransQueryWrapper.eq("bead_barcode", x.getBarCode());
                traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
                traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
                TraceTrans one = traceTransService.getOne(traceTransQueryWrapper);
                if (!Objects.isNull(one)) {
                    //添加退货缓存记录
                    TraceTrans traceTransBean = new TraceTrans();
                    traceTransBean.setQrCode(one.getQrCode());
                    traceTransBean.setSapCustno(one.getSapCustno());
                    traceTransBean.setCustName(one.getCustName());
                    traceTransBean.setCustType(Constant.USER_TYPE.SUER_SP);
                    traceTransBean.setTransType(Constant.TRANSTYPE.RETURN_DRAFT);
                    traceTransBean.setTimeStamp(DateUtil.getDate());
                    traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
                    traceTransBean.setCreatedTime(new Date());
                    traceTransBean.setCreatedBy(usetName);
                    traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                    traceTransBean.setCustomerGpsId(one.getCustomerGpsId());
                    traceTransBean.setVersion(0);
                    traceTransBean.setBeadBarcode(one.getBeadBarcode());
                    traceTransBean.setGyDoNumber(one.getGyDoNumber());
                    traceTransBean.setSkuCode(one.getSkuCode());
                    traceTransBean.setLinkType(one.getLinkType());
                    traceTransBean.setOrderNo(one.getOrderNo());
                    traceTransBean.setCustomerGpsFactoryName(customerGpsFactoryName);
                    traceTransBean.setRefundTraceOptype(Constant.REFUNDTRACE_OPTYPE.REFUND_SINGLE);
                    traceTransService.save(traceTransBean);
                }
                //查询扫描的缓存数据是否是最后一个，是的话添加退单完成记录
                QueryWrapper traceTransListQueryWrapper = new QueryWrapper();
                traceTransListQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
                traceTransListQueryWrapper.eq("trans_type", Constant.TRANSTYPE.RETURN_DRAFT);
                traceTransListQueryWrapper.eq("order_no", getSpCancellationOfOrderSingleDto.getOrderNo());
                // 确定扫的数量是订单的数量则进行取消操作(根据出库的数量惊醒判断)
                if (this.traceTransService.count(traceTransListQueryWrapper) == getSpCancellationOfOrderSingleDto.getSkucodeSum()) {
                    List<TraceTrans> returnDraftList = traceTransService.list(traceTransListQueryWrapper);
                    for (TraceTrans traceTrans : returnDraftList) {
                        //修改主数据退单状态
                        QueryWrapper qrQueryWrapper = new QueryWrapper();
                        qrQueryWrapper.eq("qr_code", traceTrans.getQrCode());
                        qrQueryWrapper.eq("bead_barcode", traceTrans.getBeadBarcode());
                        TraceMdmQrCode traceMdmQrCodeBean = new TraceMdmQrCode();
                        traceMdmQrCodeBean.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SY_FALSE);
                        this.baseMapper.update(traceMdmQrCodeBean, qrQueryWrapper);
                        //修改transType类型为退单状态
                        traceTrans.setTransType(Constant.TRANSTYPE.RETURN);
                        traceTrans.setTimeZone(DateUtil.getDate());
                        traceTransMapper.updateById(traceTrans);
                    }
                    //删除出库记录
                    this.traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery()
                            .eq(TraceTrans::getOrderNo, getSpCancellationOfOrderSingleDto.getOrderNo())
                            .eq(TraceTrans::getTransType, Constant.TRANSTYPE.OUT)
                            .eq(TraceTrans::getSapCustno, userCustCode));
                    //删除订单出库记录
                    QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
                    orderNoRecordQueryWrapper.eq("order_no", getSpCancellationOfOrderSingleDto.getOrderNo());
                    orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
                    orderNoRecordService.remove(orderNoRecordQueryWrapper);
                    // 保存退单数据
                    OrderNoRecord orderNoRecord = new OrderNoRecord();
                    orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
                    orderNoRecord.setOrderNo(getSpCancellationOfOrderSingleDto.getOrderNo());
                    orderNoRecordService.save(orderNoRecord);
                    //溯源同步rtm订单状态
                    OrderStatusForm rtmtoparm2 = new OrderStatusForm();
                    rtmtoparm2.setChannel(1);
                    rtmtoparm2.setOrderNo(Arrays.asList(getSpCancellationOfOrderSingleDto.getOrderNo()));
                    rtmtoparm2.setCancelDate(getcurrentDateStr());
                    rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                    rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.tm_cancel_succeeded);
                    rtmtoparm2.setRefundTraceOptype(Constant.RTM_CANCEL_ORDER_SINGLE_SCAN_TYPE.TYPE_TWO);
                    tailInteractiveService.toRtm(rtmtoparm2);
                    //删除天猫pc端的订单信息
                    rtmOrderTmMasterDataMapper.delete(Wrappers.<RtmOrderTmMasterData>lambdaQuery().eq(RtmOrderTmMasterData::getOrderNo, getSpCancellationOfOrderSingleDto.getOrderNo()));
                } else {
                    //溯源同步rtm订单状态(同时告知rtm逐条取消的状态)
                    OrderStatusForm rtmtoparm2 = new OrderStatusForm();
                    rtmtoparm2.setChannel(1);
                    rtmtoparm2.setOrderNo(Arrays.asList(getSpCancellationOfOrderSingleDto.getOrderNo()));
                    rtmtoparm2.setCancelDate(getcurrentDateStr());
                    rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                    // 状态不更改直至取消完全才更改状态
                    //rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                    rtmtoparm2.setRefundTraceOptype(Constant.RTM_CANCEL_ORDER_SINGLE_SCAN_TYPE.TYPE_TWO);
                    tailInteractiveService.toRtm(rtmtoparm2);
                }
            });
        } else {
            //normalOrderCancel(getSpCancellationOfOrderSingleDto, usetName, checkInAndOutVoList, customerGpsFactoryName);
            //使用新的方法取消normal订单
            normalOrderCancel_bak(getSpCancellationOfOrderSingleDto, usetName, checkInAndOutVoList, customerGpsFactoryName, userCustCode);
        }
        return new ResponseResult();
    }

    /**
     * 备份normal订单取消
     *
     * @param getSpCancellationOfOrderSingleDto
     * @param usetName
     * @param checkInAndOutVoList
     * @param customerGpsFactoryName
     * @param userCustCode
     */
    private void normalOrderCancel_bak(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto, String usetName, List<CheckInAndOutVo> checkInAndOutVoList, String customerGpsFactoryName, String userCustCode) {
        checkInAndOutVoList.forEach(x -> {
            QueryWrapper traceTransQueryWrapper = new QueryWrapper();
            traceTransQueryWrapper.eq("qr_code", x.getQrCode());
            traceTransQueryWrapper.eq("bead_barcode", x.getBarCode());
            traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
            traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
            TraceTrans one = traceTransService.getOne(traceTransQueryWrapper);
            if (!Objects.isNull(one)) {
                //添加退货缓存记录
                TraceTrans traceTransBean = new TraceTrans();
                traceTransBean.setQrCode(one.getQrCode());
                traceTransBean.setSapCustno(one.getSapCustno());
                traceTransBean.setCustName(one.getCustName());
                traceTransBean.setCustType(Constant.USER_TYPE.SUER_SP);
                traceTransBean.setTransType(Constant.TRANSTYPE.RETURN_DRAFT);
                traceTransBean.setTimeStamp(DateUtil.getDate());
                traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
                traceTransBean.setCreatedTime(new Date());
                traceTransBean.setCreatedBy(usetName);
                traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                traceTransBean.setCustomerGpsId(one.getCustomerGpsId());
                traceTransBean.setVersion(0);
                traceTransBean.setBeadBarcode(one.getBeadBarcode());
                traceTransBean.setGyDoNumber(one.getGyDoNumber());
                traceTransBean.setSkuCode(one.getSkuCode());
                traceTransBean.setLinkType(one.getLinkType());
                traceTransBean.setOrderNo(one.getOrderNo());
                traceTransBean.setCustomerGpsFactoryName(customerGpsFactoryName);
                traceTransBean.setRefundTraceOptype(Constant.REFUNDTRACE_OPTYPE.REFUND_SINGLE);
                traceTransService.save(traceTransBean);
            }
            //查询扫描的缓存数据是否是最后一个，是的话添加退单完成记录
            QueryWrapper traceTransListQueryWrapper = new QueryWrapper();
            traceTransListQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
            traceTransListQueryWrapper.eq("trans_type", Constant.TRANSTYPE.RETURN_DRAFT);
            traceTransListQueryWrapper.eq("order_no", getSpCancellationOfOrderSingleDto.getOrderNo());
            // 确定扫的数量是订单的数量则进行取消操作(根据出库的数量惊醒判断)
            if (this.traceTransService.count(traceTransListQueryWrapper) == getSpCancellationOfOrderSingleDto.getSkucodeSum()) {
                List<TraceTrans> returnDraftList = traceTransService.list(traceTransListQueryWrapper);
                for (TraceTrans traceTrans : returnDraftList) {
                    //修改主数据退单状态
                    QueryWrapper qrQueryWrapper = new QueryWrapper();
                    qrQueryWrapper.eq("qr_code", traceTrans.getQrCode());
                    qrQueryWrapper.eq("bead_barcode", traceTrans.getBeadBarcode());
                    TraceMdmQrCode traceMdmQrCodeBean = new TraceMdmQrCode();
                    traceMdmQrCodeBean.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SY_FALSE);
                    this.baseMapper.update(traceMdmQrCodeBean, qrQueryWrapper);
                    //修改transType类型为退单状态
                    traceTrans.setTransType(Constant.TRANSTYPE.RETURN);
                    traceTrans.setTimeZone(DateUtil.getDate());
                    traceTransMapper.updateById(traceTrans);
                }
                //删除出库记录
                this.traceTransService.remove(Wrappers.<TraceTrans>lambdaQuery()
                        .eq(TraceTrans::getOrderNo, getSpCancellationOfOrderSingleDto.getOrderNo())
                        .eq(TraceTrans::getTransType, Constant.TRANSTYPE.OUT)
                        .eq(TraceTrans::getSapCustno, userCustCode));
                //删除订单出库记录
                QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
                orderNoRecordQueryWrapper.eq("order_no", getSpCancellationOfOrderSingleDto.getOrderNo());
                orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
                orderNoRecordService.remove(orderNoRecordQueryWrapper);
                // 保存退单数据
                OrderNoRecord orderNoRecord = new OrderNoRecord();
                orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
                orderNoRecord.setOrderNo(getSpCancellationOfOrderSingleDto.getOrderNo());
                orderNoRecordService.save(orderNoRecord);
                //溯源同步rtm订单状态
                OrderStatusForm rtmtoparm2 = new OrderStatusForm();
                rtmtoparm2.setChannel(1);
                rtmtoparm2.setOrderNo(Arrays.asList(getSpCancellationOfOrderSingleDto.getOrderNo()));
                rtmtoparm2.setCancelDate(getcurrentDateStr());
                //normal订单状态带确认
                rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.tm_cancel_succeeded);
                rtmtoparm2.setRefundTraceOptype(Constant.RTM_CANCEL_ORDER_SINGLE_SCAN_TYPE.TYPE_TWO);
                tailInteractiveService.toRtm(rtmtoparm2);
            } else {
                //溯源同步rtm订单状态(同时告知rtm逐条取消的状态)
                OrderStatusForm rtmtoparm2 = new OrderStatusForm();
                rtmtoparm2.setChannel(1);
                rtmtoparm2.setOrderNo(Arrays.asList(getSpCancellationOfOrderSingleDto.getOrderNo()));
                rtmtoparm2.setCancelDate(getcurrentDateStr());
                //normal订单状态带确认
                rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
                // 状态不更改直至取消完全才更改状态
                //rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped_receiving_succeeded);
                rtmtoparm2.setRefundTraceOptype(Constant.RTM_CANCEL_ORDER_SINGLE_SCAN_TYPE.TYPE_TWO);
                tailInteractiveService.toRtm(rtmtoparm2);
            }
        });
    }


    /**
     * normal订单退单逻辑，旧版
     *
     * @param getSpCancellationOfOrderSingleDto
     * @param usetName
     * @param checkInAndOutVoList
     * @param customerGpsFactoryName
     */
    private void normalOrderCancel(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto, String usetName, List<CheckInAndOutVo> checkInAndOutVoList, String customerGpsFactoryName) {
        checkInAndOutVoList.forEach(x -> {
            QueryWrapper traceTransQueryWrapper = new QueryWrapper();
            traceTransQueryWrapper.eq("qr_code", x.getQrCode());
            traceTransQueryWrapper.eq("bead_barcode", x.getBarCode());
            traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
            traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
            TraceTrans one = traceTransService.getOne(traceTransQueryWrapper);
            if (!Objects.isNull(one)) {
                //添加退货记录
                TraceTrans traceTransBean = new TraceTrans();
                traceTransBean.setQrCode(one.getQrCode());
                traceTransBean.setSapCustno(one.getSapCustno());
                traceTransBean.setCustName(one.getCustName());
                traceTransBean.setCustType(Constant.USER_TYPE.SUER_SP);
                traceTransBean.setTransType(Constant.TRANSTYPE.RETURN);
                traceTransBean.setTimeStamp(DateUtil.getDate());
                traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
                traceTransBean.setCreatedTime(new Date());
                traceTransBean.setCreatedBy(usetName);
                traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
                traceTransBean.setCustomerGpsId(one.getCustomerGpsId());
                traceTransBean.setVersion(0);
                traceTransBean.setBeadBarcode(one.getBeadBarcode());
                traceTransBean.setGyDoNumber(one.getGyDoNumber());
                traceTransBean.setSkuCode(one.getSkuCode());
                traceTransBean.setLinkType(one.getLinkType());
                traceTransBean.setOrderNo(one.getOrderNo());
                traceTransBean.setCustomerGpsFactoryName(customerGpsFactoryName);
                traceTransService.save(traceTransBean);
                //修改主数据退单状态
                QueryWrapper qrQueryWrapper = new QueryWrapper();
                qrQueryWrapper.eq("qr_code", one.getQrCode());
                qrQueryWrapper.eq("bead_barcode", one.getBeadBarcode());
                TraceMdmQrCode traceMdmQrCodeBean = new TraceMdmQrCode();
                traceMdmQrCodeBean.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SY_FALSE);
                this.baseMapper.update(traceMdmQrCodeBean, qrQueryWrapper);
                //删除出库记录
                this.traceTransService.removeById(one.getTransId());
                //删除订单出库记录
                QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
                orderNoRecordQueryWrapper.eq("order_no", one.getOrderNo());
                orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
                orderNoRecordService.remove(orderNoRecordQueryWrapper);
            }
            //查询是否是最后一个是的话添加退单完成记录
            QueryWrapper traceTransListQueryWrapper = new QueryWrapper();
            traceTransListQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
            traceTransListQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
            traceTransListQueryWrapper.eq("order_no", getSpCancellationOfOrderSingleDto.getOrderNo());
            if (this.traceTransService.count(traceTransListQueryWrapper) <= 0) {
                OrderNoRecord orderNoRecord = new OrderNoRecord();
                orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
                orderNoRecord.setOrderNo(getSpCancellationOfOrderSingleDto.getOrderNo());
                orderNoRecordService.save(orderNoRecord);
            }
        });
    }

    @Override
    public ResponseResult checkSingleOrderSure(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto) throws JsonProcessingException {
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        if (getSpCancellationOfOrderSingleDto.getList().isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2040);
        }
        //校验当前二维码条形码是否有重复
        ResponseResult filterResult = this.getFilter(getSpCancellationOfOrderSingleDto.getList());
        if (!filterResult.isResult()) {
            return filterResult;
        }
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.SUER_SP, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(getSpCancellationOfOrderSingleDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }
        //批量校验
        Map<String, String> map = getSpCancellationOfOrderSingleDto.getList().stream().collect(Collectors.toMap(x -> x.getQrCode(), x -> x.getBarCode()));
        ResponseResult checkInAndOut1 = this.checkInAndOutService.getCheckInAndOutByList(map, Constant.BARCODETYPE.NO, Constant.COMPLETEFLAG.COMPLETEFLAGYES, Constant.TRANSTYPE.OUT);
        if (!checkInAndOut1.isResult()) {
            return checkInAndOut1;
        }
        List<CheckInAndOutVo> checkInAndOutVoList = (List<CheckInAndOutVo>) checkInAndOut1.getData();
        List<String> qrList = checkInAndOutVoList.stream().map(x -> x.getQrCode()).collect(Collectors.toList());
        List<TraceTrans> traceTransList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.IN, Constant.USER_TYPE.SUER_RETAILER);
        if (!traceTransList.isEmpty()) {
            //如果是天猫店名单 log.info("天猫订单门店确认收货亦可以逐条退款");
            int sign = 0;
            for (TraceTrans traceTrans : traceTransList) {
                String orderNoPrefix = traceTrans.getOrderNo().substring(0, 1);
                if (!Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(orderNoPrefix)) {
                    sign = 1;
                    break;
                } else {
                    sign = 2;
                }
            }
            if (sign == 1) {
                log.info("TraceMdmQrCodeServiceImpl-checkSingleOrderSure-traceTransList.isEmpty(): is not null");
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2094);
            }
        }
        //查看记录是否存在
        List<TraceTrans> traceTransOutList = this.getTraceTransListByQrCode(qrList, Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
        if (traceTransOutList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-checkSingleOrderSure-TraceTransList.isEmpty(): is null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095);
        }
        List<TraceTrans> errorList = traceTransOutList.stream().filter(item -> !qrList.contains(item.getQrCode())).collect(Collectors.toList());
        if (!errorList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-checkSingleOrderSure-errorList.isEmpty() is not null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095, errorList);
        }
        //校验条码是否属于该订单
        List<TraceTrans> errorCurrentOrderList = traceTransOutList.stream().filter(item -> !Objects.equals(item.getOrderNo(), getSpCancellationOfOrderSingleDto.getOrderNo())).collect(Collectors.toList());
        if (!errorCurrentOrderList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-checkSingleOrderSure-errorList.isEmpty() is not null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2120, errorList);
        }
        // 查询订单出库的总数
        int outCount = traceTransService.count(Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.OUT)
                .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP)
                .eq(TraceTrans::getOrderNo, getSpCancellationOfOrderSingleDto.getOrderNo())
                .eq(TraceTrans::getSapCustno, userCustCode));
        // 判断是否是天猫订单，天猫订单特殊处理，记录缓存扫描，非退单，当扫描的数量等于订单的数量时，更改订单的状态，同时通知rtm，并生成退单的数据，删除保存的扫码数据
        String orderSource = (getSpCancellationOfOrderSingleDto.getOrderNo().length() > 0
                && Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(getSpCancellationOfOrderSingleDto.getOrderNo().substring(0, 1))) ?
                Constant.RTMORDER_SOURCE.TM : Constant.RTMORDER_SOURCE.GY;
        if (Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(orderSource)) {
            // 天猫订单特殊处理
            //订单总数
            Integer skucodeSum = getSpCancellationOfOrderSingleDto.getSkucodeSum();
            //出库数量小于订单总数进行错误提示
            if (outCount < skucodeSum) {
                //校验通过后的需要退回的数据
                long size = qrList.stream().distinct().count();
                //计算已经部分出库的数据
                QueryWrapper traceTransListQueryWrapper = new QueryWrapper();
                traceTransListQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
                traceTransListQueryWrapper.eq("trans_type", Constant.TRANSTYPE.RETURN_DRAFT);
                traceTransListQueryWrapper.eq("order_no", getSpCancellationOfOrderSingleDto.getOrderNo());
                int returnDraftCount = traceTransService.count(traceTransListQueryWrapper);
                int allCount = returnDraftCount + Integer.valueOf(String.valueOf(size));
                //已扫的数量 等于出库的数量则进行提示
                if (allCount >= outCount) {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2122);
                } else {
                    log.info("逐条取消部分出库没有满足出库数等于扫码退单数");
                }
            } else {
                log.info("该订单为全部出库：{}", getSpCancellationOfOrderSingleDto.getOrderNo());
            }

        } else {
            log.info("非天猫订单也需进行验证：{}", getSpCancellationOfOrderSingleDto.getOrderNo());
            //多仓需求需要添加校验
            if (moreCdcCheckOrderNum(getSpCancellationOfOrderSingleDto, qrList, outCount)) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2122);
            }
        }
        return new ResponseResult();
    }

    /**
     * 多仓退单需求暂时注释
     *
     * @param getSpCancellationOfOrderSingleDto
     * @param qrList
     * @param outCount
     * @return
     */
    boolean moreCdcCheckOrderNum(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto, List<String> qrList, int outCount) {
        //订单总数
        Integer skucodeSum = getSpCancellationOfOrderSingleDto.getSkucodeSum();
        //出库数量小于订单总数进行错误提示
        if (outCount < skucodeSum) {
            //校验通过后的需要退回的数据
            long size = qrList.stream().distinct().count();
            //计算已经部分出库的数据
            QueryWrapper traceTransListQueryWrapper = new QueryWrapper();
            traceTransListQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
            traceTransListQueryWrapper.eq("trans_type", Constant.TRANSTYPE.RETURN_DRAFT);
            traceTransListQueryWrapper.eq("order_no", getSpCancellationOfOrderSingleDto.getOrderNo());
            int returnDraftCount = traceTransService.count(traceTransListQueryWrapper);
            int allCount = returnDraftCount + Integer.valueOf(String.valueOf(size));
            //已扫的数量 等于出库的数量则进行提示
            if (allCount >= outCount) {
                return true;
            } else {
                log.info("逐条取消部分出库没有满足出库数等于扫码退单数不提示");
            }
        } else {
            log.info("该订单为全部出库：{}", getSpCancellationOfOrderSingleDto.getOrderNo());
        }
        return false;
    }

    @Override
    @Transactional
    public ResponseResult getSpCancellationOfOrderNew(GetSpCancellationOfOrderDto getSpCancellationOfOrderDto) throws JsonProcessingException {
        log.info("getSpCancellationOfOrderNew service params:{}", getSpCancellationOfOrderDto);
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String usetName = UserUtil.getUserData().getUser().getCode();
        //查看当前登录人身份
        ResponseResult customerInfoResponse = this.getCustomerInfo(userCustCode, Constant.USER_TYPE.SUER_SP, null);
        if (!customerInfoResponse.isResult()) {
            return customerInfoResponse;
        }
        CustomerInfo customerInfo = (CustomerInfo) customerInfoResponse.getData();
        //询仓库ID是否属于当前登录人
        ResponseResult gpsBean = this.getGpsBean(getSpCancellationOfOrderDto.getCustomerGpsId(), customerInfo.getId());
        if (!gpsBean.isResult()) {
            return gpsBean;
        }
        //查询仓库名称
        String factoryName = null;
        BaseCustomerGps baseCustomerGps = (BaseCustomerGps) gpsBean.getData();
        if (baseCustomerGps != null) {
            factoryName = baseCustomerGps.getFactoryName();
        }
        //判断订单是否是天猫订单，如果是天猫订单则进行提示不允许整单退单（调用rtm接口返回订单状态）
        ResponseResult x1 = checkOrderSource(getSpCancellationOfOrderDto.getOrderNo(), 1);
        if (x1 != null) {
            //天猫订单直接取消
            OrderNoRecord orderNoRecord = new OrderNoRecord();
            orderNoRecord.setOrderNo(getSpCancellationOfOrderDto.getOrderNo());
            orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
            orderNoRecordService.save(orderNoRecord);
            QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
            orderNoRecordQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
            orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
            OrderNoRecord one = orderNoRecordService.getOne(orderNoRecordQueryWrapper);
            if (!Objects.isNull(one)) {
                orderNoRecordService.removeById(one.getId());
            }
            //溯源同步rtm订单状态
            OrderStatusForm rtmtoparm2 = new OrderStatusForm();
            rtmtoparm2.setChannel(1);
            rtmtoparm2.setOrderNo(Arrays.asList(getSpCancellationOfOrderDto.getOrderNo()));
            rtmtoparm2.setCancelDate(getcurrentDateStr());
            rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
            rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.tm_cancel_succeeded);
            rtmtoparm2.setRefundTraceOptype(Constant.RTM_CANCEL_ORDER_SINGLE_SCAN_TYPE.TYPE_ONE);
            tailInteractiveService.toRtm(rtmtoparm2);
            return new ResponseResult();
        }
        //其他订单，是normal订单如果为空，则直接进行取消,不为空则直接按照原逻辑处理
        QueryWrapper traceTransQueryWrapper = new QueryWrapper();
        traceTransQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
        List<TraceTrans> traceTransList = this.traceTransService.list(traceTransQueryWrapper);
        if (traceTransList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrder-traceTransList.isEmpty(): is  null");
            //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
            OrderNoRecord orderNoRecord = new OrderNoRecord();
            orderNoRecord.setOrderNo(getSpCancellationOfOrderDto.getOrderNo());
            orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
            orderNoRecordService.save(orderNoRecord);
            QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
            orderNoRecordQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
            orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
            OrderNoRecord one = orderNoRecordService.getOne(orderNoRecordQueryWrapper);
            if (!Objects.isNull(one)) {
                orderNoRecordService.removeById(one.getId());
            }
            //溯源同步rtm订单状态
            OrderStatusForm rtmtoparm2 = new OrderStatusForm();
            rtmtoparm2.setChannel(1);
            rtmtoparm2.setOrderNo(Arrays.asList(getSpCancellationOfOrderDto.getOrderNo()));
            rtmtoparm2.setCancelDate(getcurrentDateStr());
            rtmtoparm2.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
            rtmtoparm2.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.tm_cancel_succeeded);
            rtmtoparm2.setRefundTraceOptype(Constant.REFUNDTRACE_OPTYPE.REFUND_All);
            tailInteractiveService.toRtm(rtmtoparm2);
            return new ResponseResult();
        }
        List<TraceTrans> traceTransList_ = traceTransList.stream().filter(item -> Constant.USER_TYPE.SUER_RETAILER.equalsIgnoreCase(item.getCustType())).collect(Collectors.toList());
        if (!traceTransList_.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrder-traceTransList_.isEmpty(): is  not null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2090);
        }
        traceTransQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
        traceTransQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
        List<TraceTrans> tList = this.traceTransService.list(traceTransQueryWrapper);
        if (tList.isEmpty()) {
            log.info("TraceMdmQrCodeServiceImpl-getSpCancellationOfOrder-tList.isEmpty(): is  null");
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2095);
        }
        final String customerGpsFactoryName = factoryName;
        //添加记录
        tList.forEach(x -> {
            TraceTrans traceTransBean = new TraceTrans();
            traceTransBean.setQrCode(x.getQrCode());
            traceTransBean.setSapCustno(x.getSapCustno());
            traceTransBean.setCustName(x.getCustName());
            traceTransBean.setCustType(Constant.USER_TYPE.SUER_SP);
            traceTransBean.setTransType(Constant.TRANSTYPE.RETURN);
            traceTransBean.setTimeStamp(DateUtil.getDate());
            traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTransBean.setCreatedTime(new Date());
            traceTransBean.setCreatedBy(usetName);
            traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTransBean.setCustomerGpsId(x.getCustomerGpsId());
            traceTransBean.setVersion(0);
            traceTransBean.setBeadBarcode(x.getBeadBarcode());
            traceTransBean.setGyDoNumber(x.getGyDoNumber());
            traceTransBean.setSkuCode(x.getSkuCode());
            traceTransBean.setLinkType(x.getLinkType());
            traceTransBean.setOrderNo(getSpCancellationOfOrderDto.getOrderNo());
            traceTransBean.setCustomerGpsFactoryName(customerGpsFactoryName);
            traceTransBean.setRefundTraceOptype(Constant.REFUNDTRACE_OPTYPE.REFUND_All);
            traceTransService.save(traceTransBean);
        });
        //退单记录主数据状态
        tList.forEach(x -> {
            QueryWrapper qrQueryWrapper = new QueryWrapper();
            qrQueryWrapper.eq("qr_code", x.getQrCode());
            qrQueryWrapper.eq("bead_barcode", x.getBeadBarcode());
            TraceMdmQrCode traceMdmQrCodeBean = new TraceMdmQrCode();
            traceMdmQrCodeBean.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SY_FALSE);
            this.baseMapper.update(traceMdmQrCodeBean, qrQueryWrapper);
        });
        //删除出库记录
        this.traceTransService.remove(traceTransQueryWrapper);
        OrderNoRecord orderNoRecord = new OrderNoRecord();
        orderNoRecord.setOrderNo(getSpCancellationOfOrderDto.getOrderNo());
        orderNoRecord.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_TWO);
        orderNoRecordService.save(orderNoRecord);
        QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
        orderNoRecordQueryWrapper.eq("order_no", getSpCancellationOfOrderDto.getOrderNo());
        orderNoRecordQueryWrapper.eq("order_status", Constant.ORDERStATUS.ORDERStATUS_SIX);
        OrderNoRecord one = orderNoRecordService.getOne(orderNoRecordQueryWrapper);
        if (!Objects.isNull(one)) {
            orderNoRecordService.removeById(one.getId());
        }
        return new ResponseResult();
    }

    @Override
    public ResponseResult pullAfterSaleReturnOrder(PullAfterSaleReturnOrderDto pullAfterSaleReturnOrderDto) {
        List<AfterSaleReturnOrderVo> afterSaleReturnOrderVos = this.baseMapper.pullAfterSaleReturnOrder(pullAfterSaleReturnOrderDto);
        return ResponseResult.success(afterSaleReturnOrderVos);
    }

    /**
     * 同步出库完成至RTM
     */
    @Override
    public void syncTpOrderOutToRtm() {
        List<String> orderList = traceOrderOutPushLogMapper.getWaitSyncTpOutOrderList(Constant.TRANSTYPE.OUT);
        log.info("==####同步出库完成至RTM，查询到订单列表，orderList:{}",JsonUtil.toJSONString(orderList));
        if(CollectionUtils.isEmpty(orderList)){
            return;
        }
        TraceOrderOutPushLog outPushLog = traceOrderOutPushLogMapper.queryTraceOrderOutPushLogByOrder(orderList.get(0),Constant.TRANSTYPE.OUT);
        OrderStatusForm orderStatusForm = new OrderStatusForm();
        orderStatusForm.setOrderNo(orderList);
        orderStatusForm.setOrderStatus(Constant.ORDERStATUS.ORDERStATUS_SIX);
        orderStatusForm.setSecondLevelOrderStatus(Constant.RTM_ORDER_TWO_LEVEL_STATUS.shipped);
        orderStatusForm.setSubmitShipGoodsDate(outPushLog.getSubmitShipGoodsDate());
        //channel：出库完成捡漏推送
        orderStatusForm.setChannel(6);
        tailInteractiveService.toRtmJD(orderStatusForm);
    }

    /**
     * 定时刷新标签打印Do单号
     * @param beginDate
     * @return
     */
    @Override
    public ResponseResult autoRefreshLabelPrintDo(String beginDate) {
        Integer count = traceOrderOutPushLogMapper.autoRefreshLabelPrintDo();
        log.info("==####刷新标签打印Do单号，成功刷新条数，count：{}",count);
        return ResponseResult.seccess();
    }

    /**
     * 第三方外运上传条码二维码重复数据自动更新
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
    @Override
    public void thirdPartSyncBarCodeAutoUpdate() {
        //1.查询待更新的条形码列表
        List<String> waitProcessBarCodeList = traceOrderOutPushLogMapper.getWaitProcessBarCode();
        log.info("==####第三方外运上传条码二维码重复数据自动更新，查询到待更新条形码列表：{}",JsonUtil.toJSONString(waitProcessBarCodeList));
        if(!CollectionUtils.isEmpty(waitProcessBarCodeList)){
            //2.更新服务商操作记录
            traceOrderOutPushLogMapper.updateWaitProcessInfo(waitProcessBarCodeList);
            //3.解绑 条码二维码绑定记录
            traceOrderOutPushLogMapper.unbindTradeMdmQrCode(waitProcessBarCodeList);
        }
    }

    /**
     * 根据qrcode和barcode查询TraceMdmQrCode
     * @param qrcodeList
     * @param barcodeList
     * @return
     */
    public List<TraceMdmQrCode> getQrCodeListByQrCodeOrBrCode(List<String> qrcodeList, List<String> barcodeList){

        List<TraceMdmQrCode> traceMdmQrCodeList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(qrcodeList)){
            //qrcodeList拆分成多个List，批次查询后合入traceMdmQrCodeList
            List<List<String>> qrCodePartition = ListUtils.partition(qrcodeList, 1400);
            for (List<String> list : qrCodePartition) {
                List<TraceMdmQrCode> qrCodeListByQrCode = this.baseMapper.getQrCodeListByQrCode(list);
                traceMdmQrCodeList.addAll(qrCodeListByQrCode);
            }
        }

        if(!CollectionUtils.isEmpty(barcodeList)){
            //barcodeList拆分成多个List，批次查询后合入traceMdmQrCodeList
            List<List<String>> barCodePartition = ListUtils.partition(barcodeList, 1400);
            for (List<String> list : barCodePartition) {
                List<TraceMdmQrCode> qrCodeListByQrCode = this.baseMapper.getQrCodeListByBrCode(list);
                traceMdmQrCodeList.addAll(qrCodeListByQrCode);
            }
        }

        //去重
        traceMdmQrCodeList = traceMdmQrCodeList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(()->new TreeSet<>(Comparator.comparing(TraceMdmQrCode::getQrCode))),ArrayList::new));

        return traceMdmQrCodeList;
    }

    /**
     * 根据qrCode和服务商SAP编码获取 traceTrans
     * @param qrCode
     * @param transType
     * @param custType
     * @param sapCustNo
     * @return
     */
    public List<TraceTrans> getTraceTransListByQrCode(String qrCode, String transType, String custType,String sapCustNo) {
        LambdaQueryWrapper<TraceTrans> traceTransQueryWrapper = new LambdaQueryWrapper<>();
        traceTransQueryWrapper.eq(TraceTrans::getQrCode, qrCode);
        if (StringUtils.isNotBlank(transType)) {
            traceTransQueryWrapper.eq(TraceTrans::getTransType, transType);
        }
        if (StringUtils.isNotBlank(custType)) {
            traceTransQueryWrapper.eq(TraceTrans::getCustType, custType);
        }
        if (StringUtils.isNotBlank(sapCustNo)) {
            traceTransQueryWrapper.eq(TraceTrans::getSapCustno, sapCustNo);
        }
        traceTransQueryWrapper.orderByDesc(TraceTrans::getCreatedTime);

        return this.traceTransService.list(traceTransQueryWrapper);
    }

    /**
     * Normal订单扫码出库时间 同步RTM
     * @param orderStatusForm
     */
    public void spScanNormalOrderSyncRtm(OrderStatusForm orderStatusForm) {
        log.info("==####Normal订单扫码出库时间同步RTM：{}", JsonUtil.toJSONString(orderStatusForm));
        if (orderStatusForm != null) {
            //同步RTM
            tailInteractiveService.toRtm(orderStatusForm);
        }
    }

    /**
     * 构建出库完成推送记录
     * @param orderNo
     * @param speGyTraceSyncTraceMaster
     * @return
     */
    public TraceOrderOutPushLog convertOutPushLog(String orderNo,SpeGyTraceSyncTraceMaster speGyTraceSyncTraceMaster){
        TraceOrderOutPushLog outPushLog = new TraceOrderOutPushLog();
        outPushLog.setOrderNo(orderNo);
        outPushLog.setSuccessFlag("0");
        //出库完成时间
        outPushLog.setSubmitShipGoodsDate(getDate(speGyTraceSyncTraceMaster));
        outPushLog.setTransType("out");
        outPushLog.setCreated(new Date());
        outPushLog.setUpdated(new Date());
        return  outPushLog;
    }

    /**
     * 获取备份目录-TraceMaster
     * @return
     * @throws JsonProcessingException
     */
    public String getTraceMasterSftpBackupsPath() throws JsonProcessingException {
        //TODO 文件备份目录调整
        String nowDate = DateUtil.formatDate(new Date(), "yyyy-MM");
        String pathName = traceMasterReamrkPath + nowDate + "/";
        log.info("==####traceMasterSftp-TraceMaster，文件备份目录，pathName:{}",pathName);
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }

}

