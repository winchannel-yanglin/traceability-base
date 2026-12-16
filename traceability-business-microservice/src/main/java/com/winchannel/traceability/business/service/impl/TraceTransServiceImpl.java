package com.winchannel.traceability.business.service.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.business.feign.FileService;
import com.winchannel.traceability.business.feign.UserInfoService;
import com.winchannel.traceability.business.mapper.TraceMdmQrCodeRecordMapper;
import com.winchannel.traceability.business.mapper.TraceTransMapper;
import com.winchannel.traceability.business.service.*;
import com.winchannel.traceability.business.util.*;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.core.BeanUtil;
import com.winchannel.traceability.commons.domain.base.model.Base;
import com.winchannel.traceability.commons.domain.checkinandout.dto.CheckInAndOutDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSelectBindingDto;
import com.winchannel.traceability.commons.domain.checkinandout.vo.CheckInAndOutVo;
import com.winchannel.traceability.commons.domain.file.dto.UploadFileDto;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.model.*;
import com.winchannel.traceability.commons.domain.traceability.vo.*;
import com.winchannel.traceability.commons.domain.upload.vo.MoreSpcdcDataExport;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.commons.util.TypeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileItemFactory;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import javax.annotation.Resource;
import java.io.*;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.*;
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
public class TraceTransServiceImpl extends ServiceImpl<TraceTransMapper, TraceTrans> implements TraceTransService {
    private CloseableHttpClient httpclient = null;

    @Resource
    private TraceTransMapper traceTransMapper;
    @Resource
    private TraceMdmQrCodeRecordMapper traceMdmQrCodeRecordMapper;
    @Autowired
    private TraceMdmProductService traceMdmProductService;
    @Resource
    private FileService fileService;

    @Autowired
    private FileSystemService fileSystemService;

    @Value("${webserverconfig.sapUrl}")
    public String webServerUrl;
    @Value("${webserverconfig.sapLinkUrl}")
    public String linkServerUrl;
    @Value("${webserverconfig.username}")
    public String webServerUserName;
    @Value("${webserverconfig.password}")
    public String webServerPassWord;
    @Value("${httpClient.url}")
    public String httpClientUrl;

    @Value("${qrPath}")
    private String qrPath;
    @Value("${qrOutPath}")
    private String qrOutPath;

    @Autowired
    TraceMdmQrCodeService traceMdmQrCodeService;
    @Resource
    UserInfoService userInfoService;
    @Autowired
    RestTemplate restTemplate;
    @Autowired
    OrderNoRecordService orderNoRecordService;
    @Autowired
    OrderNoSignService orderNoSignService;

    @Resource
    private TraceMdmProductService iTraceMdmProductService;
    @Resource
    private TraceMdmQrCodeHashService iTraceMdmQrCodeHashService;
    @Resource
    private TraceLableQrcodeService traceLableQrcodeService;
    @Resource
    ISpoutTraceTransService iSpoutTraceTransService;

    @Override
    public ResponseResult getInAndOutRecordList(GetSapCustnoListDto getSapCustnoListDto) throws Exception {
        log.info("TraceTransServiceImpl-getSapCustnoListPage 请求: " + getSapCustnoListDto);
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String userCustType = infoBean.getCustType();
        PageInfo<GetInAndOutRecordVo> inAndOutRecordList = getInAndOutRecordList(getSapCustnoListDto, userCustCode, userCustType);
        if (inAndOutRecordList.getList().isEmpty()) {
            return new ResponseResult(inAndOutRecordList);
        }
        List<String> skuCodeList = inAndOutRecordList.getList().stream().map(GetInAndOutRecordVo::getSkuCode).collect(Collectors.toList());
        QueryWrapper traceMdmProductServiceQw = new QueryWrapper();
        traceMdmProductServiceQw.in("prod_code", skuCodeList);
        List<TraceMdmProduct> productlist = this.traceMdmProductService.list(traceMdmProductServiceQw);
        //把TraceMdmQrCode表list集合转为map key是sku  value为产品名称
        log.info("TraceTransServiceImpl-getSapCustnoListPage productlist: " + productlist);
        Map<String, String> traceMdmQrCodeMap = productlist.stream().collect(Collectors.toMap(x -> x.getProdCode(), x -> x.getProdName()));
        inAndOutRecordList.getList().forEach(x -> {
            GetInAndOutRecordVo x1 = x;
            x1.setProdName(traceMdmQrCodeMap.get((x).getSkuCode()));
        });
        return new ResponseResult(inAndOutRecordList);

    }

    public PageInfo<GetInAndOutRecordVo> getInAndOutRecordList(GetSapCustnoListDto getSapCustnoListDto, String userCustCode, String userCustType) {
        GetInAndOutRecordBean getInAndOutRecordBean = new GetInAndOutRecordBean();
        getInAndOutRecordBean.setSapCustno(userCustCode);
        getInAndOutRecordBean.setCustType(userCustType);
        getInAndOutRecordBean.setTransType(getSapCustnoListDto.getTransType());
        getInAndOutRecordBean.setStartTime(getSapCustnoListDto.getStartTime());
        getInAndOutRecordBean.setEndTime(getSapCustnoListDto.getEndTime());
        PageHelper.startPage(getSapCustnoListDto.getPageNum(), getSapCustnoListDto.getPageSize());
        List<GetInAndOutRecordVo> inAndOutRecordList = this.baseMapper.getInAndOutRecordList(getInAndOutRecordBean);
        PageInfo<GetInAndOutRecordVo> trBeanPageInfo = new PageInfo<>(inAndOutRecordList);
        return trBeanPageInfo;
    }

    @Override
    public void traceSyncLinkToSap() {
        log.info("--------### traceSyncLinkToSap start");
        long startTime = System.currentTimeMillis();
        List<TraceTrans> traceTransList = traceTransMapper.selectTraceByLinkType();
        List<TraceMdmQrCodeRecord> traceMdmQrCodeRecordList = traceMdmQrCodeRecordMapper.selectByCreated();
        if (traceTransList != null && traceTransList.size() > 0) {
            String transLinkXml = getTransLinkXml(traceTransList, traceMdmQrCodeRecordList);
            log.info(transLinkXml);
            JSONObject webserver = WebServerUtil.getWebserver(linkServerUrl, webServerUserName, webServerPassWord, transLinkXml);
            String responseCode = webserver.getString("responseCode");
            if ("200".equals(responseCode)) {
                log.info("----------####### 推送数据成功");
            } else {
                log.info("----------####### 推送数据失败");
            }
            log.info("--------### traceSyncLinkToSap end  结束 total" + (System.currentTimeMillis() - startTime) + "ms");
        }
    }

    @Override
    public void traceSyncLinkToSftp() throws Exception {
        log.info("--------### traceSyncLinkToSap start");
        List<TraceTrans> traceTransList = traceTransMapper.selectTraceByLinkType();
        List<TraceMdmQrCodeRecord> traceMdmQrCodeRecordList = traceMdmQrCodeRecordMapper.selectByCreated();
//        try {
        if (traceTransList != null && traceTransList.size() > 0) {
            String transLinkXml = getTransLinkXml(traceTransList, traceMdmQrCodeRecordList);
            InputStream inputStream = new ByteArrayInputStream(transLinkXml.getBytes());
            //输出文件存储路径、文件名
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String monthFolder = sdf.format(date);
            String filename = "link_replace" + "-" + monthFolder + ".xml";
            MultipartFile multipartFile = getMultipartFile(inputStream, filename);
            File file = FileUtil.multipartFileToFile(multipartFile);
//            File file = getTransLinkCsv(traceTransList, traceMdmQrCodeRecordList);
//            Date date = new Date();
//            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//            String monthFolder = sdf.format(date);
//            String fileName = "link_replace" + "-" + monthFolder + ".csv";
            String newfullpath = (getUploadPath() + filename).trim();
//            MultipartFile multipartFile = FileUtil.fileToMultipartFile(file);
//            UploadFileDto uploadFileDto = new UploadFileDto();
//            uploadFileDto.setFilePath(newfullpath);
//            uploadFileDto.setInputStream(inputStream);
//                ResponseResult responseResult = fileService.uploadFileService(uploadFileDto);
            fileSystemService.uploadFile(newfullpath,file);

            if (file.exists()){
                file.delete();
            }
//            System.out.println(responseResult);

//                //输出文件流
//                OutputStream bos = null;// 用于存储待上传文件的输出流
//                bos = new FileOutputStream(newfullpath);
//                write(inputStream, bos);
//                log.info("--------### traceSyncLinkToSftp end");
        }
//        }catch (IOException e) {
//        e.printStackTrace();
//        log.info(e.getMessage());
//        log.info("--------### traceSyncLinkToSftp error");
//    }
    }

    public File getTransLinkCsv(List<TraceTrans> traceTransList,List<TraceMdmQrCodeRecord> traceMdmQrCodeRecordList){
        //设置列名
        LinkedHashMap map = new LinkedHashMap();
        map.put("1", "MATNR");
        map.put("2", "TIMESTAMP");
        map.put("3", "VBELN");
        map.put("4", "ZQRCODE");
        map.put("5", "ZREPLQR");
        map.put("6", "ZSHIP_DOC");
        map.put("7", "ZTIMEZONE");
        map.put("8", "ZTIRESN");
        map.put("9", "SOLDTO");
        map.put("10", "RTMORDER");
        map.put("11", "STATUS");
        map.put("12", "CPLTDFLAG");

        //写入内容
        List exportData = new ArrayList<Map>();
        for (int i = 0; i < traceTransList.size(); i++) {
            TraceTrans traceTrans = traceTransList.get(i);
            log.info("$$$$$$_____qr_code" + traceTrans.getQrCode());
            TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeService.selectByQrCode(traceTrans.getQrCode());
            SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
            String timeStamp = sf.format(traceTrans.getCreatedTime());
            Map row = new LinkedHashMap<String, String>();
            row.put("1", traceMdmQrCode.getSapMaterialNumber());
            row.put("2", timeStamp);
            row.put("3", traceTrans.getGyDoNumber());
            row.put("4", traceTrans.getQrCode());
            row.put("5", "");
            row.put("6", "");
            row.put("7", "UTC+8");
            row.put("8", traceTrans.getBeadBarcode());
            if (StringUtils.isNotBlank(traceMdmQrCode.getSoldTo())) {
                row.put("9", traceMdmQrCode.getSoldTo());
            }else {
                row.put("9", "");
            }
            if (StringUtils.isNotBlank(traceMdmQrCode.getRtmOrder())) {
                row.put("10", traceMdmQrCode.getRtmOrder());
            }else {
                row.put("10", "");
            }
            if (StringUtils.isNotBlank(traceMdmQrCode.getRtmStatus())) {
                row.put("11", traceMdmQrCode.getRtmStatus());
            }else {
                row.put("11", "");
            }
            row.put("12", "");
            exportData.add(row);
        }

        if (traceMdmQrCodeRecordList != null && traceMdmQrCodeRecordList.size() > 0) {
            for (int i = 0; i < traceMdmQrCodeRecordList.size(); i++) {
                TraceMdmQrCodeRecord traceMdmQrCodeRecord = traceMdmQrCodeRecordList.get(i);
                log.info("$$$$$$_____qr_code" + traceMdmQrCodeRecord.getQrCode());
                TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeService.selectByQrCode(traceMdmQrCodeRecord.getQrCode());
                SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
                String timeStamp = sf.format(traceMdmQrCodeRecord.getCreatedTime());
                Map row = new LinkedHashMap<String, String>();
                row.put("1", traceMdmQrCodeRecord.getSapMaterialNumber());
                row.put("2", timeStamp);
                row.put("3", traceMdmQrCodeRecord.getGyDoNumber());
                row.put("4", "");
                row.put("5", traceMdmQrCodeRecord.getQrCode());
                row.put("6", "");
                row.put("7", "UTC+8");
                row.put("8", traceMdmQrCodeRecord.getBeadBarcode());
                if (StringUtils.isNotBlank(traceMdmQrCode.getSoldTo())) {
                    row.put("9", traceMdmQrCode.getSoldTo());
                }else {
                    row.put("9", "");
                }
                if (StringUtils.isNotBlank(traceMdmQrCode.getRtmOrder())) {
                    row.put("10", traceMdmQrCode.getRtmOrder());
                }else {
                    row.put("10", "");
                }
                if (StringUtils.isNotBlank(traceMdmQrCode.getRtmStatus())) {
                    row.put("11", traceMdmQrCode.getRtmStatus());
                }else {
                    row.put("11", "");
                }
                row.put("12", "");
                exportData.add(row);
            }
        }

        String path = "D:/reateCSVFile/";
        //输出文件存储路径、文件名
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String monthFolder = sdf.format(date);
        String filename = "link_replace" + "-" + monthFolder+ "-" ;
        File file = CSVGenUtils.createCSVFile(exportData, map, path, filename);
        return file;
    }

    public String getTransLinkXml(List<TraceTrans> traceTransList, List<TraceMdmQrCodeRecord> traceMdmQrCodeRecordList) {
        StringBuilder sb = new StringBuilder();
        if (traceTransList != null && traceTransList.size() > 0) {
            sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "<ns0:MT_QR_Linking_Source_RTM_CN xmlns:ns0=\"http://Goodyear.com/RTM\">\n");
            for (int i = 0; i < traceTransList.size(); i++) {
                TraceTrans traceTrans = traceTransList.get(i);
                log.info("$$$$$$_____qr_code" + traceTrans.getQrCode());
                TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeService.selectByQrCode(traceTrans.getQrCode());
                SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
                String timeStamp = sf.format(traceTrans.getCreatedTime());
                sb.append("     <Line>\n");
                sb.append("         <MATNR>" + traceMdmQrCode.getSapMaterialNumber() + "</MATNR>");
                sb.append("\r\n");
                sb.append("         <TIMESTAMP>" + timeStamp + "</TIMESTAMP>");
                sb.append("\r\n");
                sb.append("         <VBELN>" + traceTrans.getGyDoNumber() + "</VBELN>");
                sb.append("\r\n");
                sb.append("         <ZQRCODE>" + traceTrans.getQrCode() + "</ZQRCODE>");
                sb.append("\r\n");
                sb.append("         <ZREPLQR></ZREPLQR>");
                sb.append("\r\n");
                ;
                sb.append("         <ZSHIP_DOC></ZSHIP_DOC>");
                sb.append("\r\n");
                sb.append("         <ZTIMEZONE>" + "UTC+8" + "</ZTIMEZONE>");
                sb.append("\r\n");
                sb.append("         <ZTIRESN>" + traceTrans.getBeadBarcode() + "</ZTIRESN>");
                sb.append("\r\n");
                if (StringUtils.isNotBlank(traceMdmQrCode.getSoldTo())) {
                    sb.append("         <SOLDTO>" + traceMdmQrCode.getSoldTo() + "</SOLDTO>");
                    sb.append("\r\n");
                }else {
                    sb.append("         <SOLDTO/>" );
                    sb.append("\r\n");
                }
                if (StringUtils.isNotBlank(traceMdmQrCode.getRtmOrder())) {
                    sb.append("         <RTMORDER>" + traceMdmQrCode.getRtmOrder() + "</RTMORDER>");
                    sb.append("\r\n");
                }else {
                    sb.append("         <RTMORDER/>" );
                    sb.append("\r\n");
                }
                if (StringUtils.isNotBlank(traceMdmQrCode.getRtmStatus())) {
                    sb.append("         <STATUS>" + traceMdmQrCode.getRtmStatus() + "</STATUS>");
                    sb.append("\r\n");
                }else {
                    sb.append("         <STATUS/>" );
                    sb.append("\r\n");
                }
                sb.append("         <CPLTDFLAG/>");
                sb.append("\r\n");
                sb.append("     </Line>\n");
            }

            for (int i = 0; i < traceMdmQrCodeRecordList.size(); i++) {
                TraceMdmQrCodeRecord traceMdmQrCodeRecord = traceMdmQrCodeRecordList.get(i);
                log.info("$$$$$$_____qr_code" + traceMdmQrCodeRecord.getQrCode());
                TraceMdmQrCode traceMdmQrCode = traceMdmQrCodeService.selectByQrCode(traceMdmQrCodeRecord.getQrCode());
                SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
                String timeStamp = sf.format(traceMdmQrCodeRecord.getCreatedTime());
                sb.append("     <Line>\n");
                sb.append("         <MATNR>" + traceMdmQrCodeRecord.getSapMaterialNumber() + "</MATNR>");
                sb.append("\r\n");
                sb.append("         <TIMESTAMP>" + timeStamp + "</TIMESTAMP>");
                sb.append("\r\n");
                sb.append("         <VBELN>" + traceMdmQrCodeRecord.getGyDoNumber() + "</VBELN>");
                sb.append("\r\n");
                sb.append("         <ZQRCODE></ZQRCODE>");
                sb.append("\r\n");
                sb.append("         <ZREPLQR>" + traceMdmQrCodeRecord.getQrCode() + "</ZREPLQR>");
                sb.append("\r\n");
                ;
                sb.append("         <ZSHIP_DOC></ZSHIP_DOC>");
                sb.append("\r\n");
                sb.append("         <ZTIMEZONE>" + "UTC+8" + "</ZTIMEZONE>");
                sb.append("\r\n");
                sb.append("         <ZTIRESN>" + traceMdmQrCodeRecord.getBeadBarcode() + "</ZTIRESN>");
                sb.append("\r\n");
                if (StringUtils.isNotBlank(traceMdmQrCode.getSoldTo())) {
                    sb.append("         <SOLDTO>" + traceMdmQrCode.getSoldTo() + "</SOLDTO>");
                    sb.append("\r\n");
                }else {
                    sb.append("         <SOLDTO/>" );
                    sb.append("\r\n");
                }
                if (StringUtils.isNotBlank(traceMdmQrCode.getRtmOrder())) {
                    sb.append("         <RTMORDER>" + traceMdmQrCode.getRtmOrder() + "</RTMORDER>");
                    sb.append("\r\n");
                }else {
                    sb.append("         <RTMORDER/>" );
                    sb.append("\r\n");
                }
                if (StringUtils.isNotBlank(traceMdmQrCode.getRtmStatus())) {
                    sb.append("         <STATUS>" + traceMdmQrCode.getRtmStatus() + "</STATUS>");
                    sb.append("\r\n");
                }else {
                    sb.append("         <STATUS/>" );
                    sb.append("\r\n");
                }
                sb.append("     </Line>\n");
            }
            sb.append("</ns0:MT_QR_Linking_Source_RTM_CN>");
        }
        return sb.toString();
    }

    @Override
    public void insertBatch(List<TraceTrans> traceTrans) {
        int batchSize = 50;
        int total = traceTrans.size();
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
            List<TraceTrans> traceTrans1 = traceTrans.subList(start, end);
            this.baseMapper.insertBatch(traceTrans1);
        }
    }

    @Override
    public void traceSyncToSap() {
        log.info("--------### traceSyncToSap start");
        long startTime = System.currentTimeMillis();
        List<TraceTrans> traceTransList = traceTransMapper.selectTraceByCreated();
        if (traceTransList != null && traceTransList.size() > 0) {
            String transXml = WebServerUtil.getTransXml(traceTransList);
            JSONObject webserver = WebServerUtil.getWebserver(webServerUrl, webServerUserName, webServerPassWord, transXml);
            String responseCode = webserver.getString("responseCode");
            if ("200".equals(responseCode)) {
                log.info("----------####### 推送数据成功");
            } else {
                log.info("----------####### 推送数据失败");
            }
            log.info("--------### traceSyncToSap end  结束 total" + (System.currentTimeMillis() - startTime) + "ms");
        }
    }

    @Override
    public void traceSyncToSftp() {
        log.info("--------### traceSyncToSftp start");
        List<TraceTrans> traceTransList = traceTransMapper.selectTraceByCreated();
        List<String> qrcodeList = new ArrayList<>();
        if (traceTransList != null && traceTransList.size() > 0){
            for (TraceTrans trans : traceTransList) {
                qrcodeList.add(trans.getQrCode());
            }
        }
        List<TraceTrans> transList = new ArrayList<>();
        if (qrcodeList != null && qrcodeList.size() >0) {
             transList = traceTransMapper.selectTraceByQrcode(qrcodeList);
        }
        try {
            if (transList != null && transList.size() > 0) {
                String transXml = WebServerUtil.getTransXml(transList);
                InputStream inputStream = new ByteArrayInputStream(transXml.getBytes());
                //输出文件存储路径、文件名
                Date date = new Date();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String monthFolder = sdf.format(date);
                String filename = "trace_trans" + "-" + monthFolder + ".xml";
                MultipartFile multipartFile = getMultipartFile(inputStream, filename);
                File file = FileUtil.multipartFileToFile(multipartFile);
                String newfullpath = (getUploadPath() + filename).trim();
                UploadFileDto uploadFileDto = new UploadFileDto();
                uploadFileDto.setInputStream(inputStream);
                uploadFileDto.setFilePath(newfullpath);
//                ResponseResult responseResult1 = fileService.uploadFileService(uploadFileDto);
                fileSystemService.uploadFile(newfullpath,file);
//            System.out.println(responseResult);
//                //输出文件流
//                OutputStream bos = null;// 用于存储待上传文件的输出流
//                bos = new FileOutputStream(newfullpath);
//                write(inputStream, bos);
//                log.info("--------### traceSyncToSftp end");
//                File file = new File(newfullpath);

            }
        }catch (Exception e) {
            e.printStackTrace();
            log.info(e.getMessage());
            log.info("--------### traceSyncToSftp error");
        }
    }

    @Override
    public List<ScanDataVo> getSapDnCodeList(GetDnCodeListDto getDnCodeListDto,String custType,String transType) {
        return this.baseMapper.getListByDnCode(getDnCodeListDto.getDnCode(),custType,transType);
    }


    public static String postString(CloseableHttpClient httpclient, String url, String parameters, String username,
                                    String password) throws ClientProtocolException, IOException {
        log.info("------### " + " post url:" + url);
        log.info("------### " + " post body:" + parameters);

        HttpPost httpost = new HttpPost(url);
        String result = null;
        if (httpost != null & parameters != null && !"".equals(parameters.trim())) {
            // 建立一个NameValuePair数组，用于存储欲传送的参数
            httpost.addHeader("Content-type", "text/xml;charset=UTF-8");
            httpost.addHeader("Authorization", getAuthHeader(username, password));
            httpost.setEntity(new StringEntity(parameters, Charset.forName("UTF-8")));
            HttpResponse response;
            response = httpclient.execute(httpost);
            int statusCode = response.getStatusLine().getStatusCode();
            if (statusCode == 200) {
                log.info("------### " + " response success statusCode = " + statusCode);
            } else {
                log.info("------### " + " response error，statusCode=" + statusCode);
            }
            // Read the response body
            result = EntityUtils.toString(response.getEntity());
            log.info("------### " + " response:" + result);
        }
        return result;
    }

    private static String getAuthHeader(String username, String password) {
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.encodeBase64(auth.getBytes(Charset.forName("US-ASCII")));
        String authHeader = "Basic " + new String(encodedAuth);
        return authHeader;
    }


    public String getUploadPath() {
        Date date = new Date();
        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM");
        String mf = sf.format(date);
        String pathName = "/"+qrOutPath;
//        String filepath = "E:" + File.separator + pathName ;
//        File f = new File(filepath);// 此目录的文件对象
//        if (!f.exists()) {
//            f.mkdirs();// 如果目录不存在，则创建之
//        }
//        return filepath;
//        String filepath =   "dataSync" + File.separator+ mf+ File.separator;
        File f = new File(pathName);// 此目录的文件对象
        if (!f.exists()) {
            f.mkdirs();// 如果目录不存在，则创建之
        }
        return pathName;
    }

//    public String getLinkUploadPath() {
//        Date date = new Date();
//        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM");
//        String mf = sf.format(date);
//        String pathName = "Link_Replace" + File.separator + mf + File.separator;
//        String filepath = "E:" + File.separator + pathName ;
//        File f = new File(filepath);// 此目录的文件对象
//        if (!f.exists()) {
//            f.mkdirs();// 如果目录不存在，则创建之
//        }
//        return filepath;
//    }


    /**
     * 获取封装得MultipartFile
     *
     * @param inputStream inputStream
     * @param fileName    fileName
     * @return MultipartFile
     */
    public MultipartFile getMultipartFile(InputStream inputStream, String fileName) {
        FileItem fileItem = createFileItem(inputStream, fileName);
        //CommonsMultipartFile是feign对multipartFile的封装，但是要FileItem类对象
        return new CommonsMultipartFile(fileItem);
    }


    /**
     * FileItem类对象创建
     *
     * @param inputStream inputStream
     * @param fileName    fileName
     * @return FileItem
     */
    public FileItem createFileItem(InputStream inputStream, String fileName) {
        FileItemFactory factory = new DiskFileItemFactory(16, null);
        String textFieldName = "file";
        FileItem item = factory.createItem(textFieldName, MediaType.MULTIPART_FORM_DATA_VALUE, true, fileName);
        int bytesRead = 0;
        byte[] buffer = new byte[8192];
        OutputStream os = null;
        //使用输出流输出输入流的字节
        try {
            os = item.getOutputStream();
            while ((bytesRead = inputStream.read(buffer, 0, 8192)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            inputStream.close();
        } catch (IOException e) {
            log.error("Stream copy exception", e);
            throw new IllegalArgumentException("文件上传失败");
        } finally {
            if (os != null) {
                try {
                    os.close();
                } catch (IOException e) {
                    log.error("Stream close exception", e);

                }
            }
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    log.error("Stream close exception", e);
                }
            }
        }

        return item;
    }

    @Override
    public ResponseResult delectTraceTrans(String dnCode) throws Exception {
        log.info("TraceTransServiceImpl-delectTraceTrans 请求： " + dnCode);
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String userCustName = infoBean.getCustName();
        String usetName = UserUtil.getUserData().getUser().getCode();
        ResponseResult customerInfoByCustCode = userInfoService.getCustomerInfoByCustCode(userCustCode);
        if (!customerInfoByCustCode.getCode().equals(BusinessCode.CODE_OK)) {
            return customerInfoByCustCode;
        }
        if (Objects.isNull(customerInfoByCustCode.getData())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2014);
        }
        CustomerInfo customerInfo = JSON.parseObject(JSON.toJSONString(customerInfoByCustCode.getData()), CustomerInfo.class);
        if (!customerInfo.getCustType().equals(Constant.USER_TYPE.USER_CDC)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2017);
        }
        QueryWrapper deleteTraceTransQw = new QueryWrapper();
        deleteTraceTransQw.eq("gy_do_number", dnCode);
        List<TraceMdmQrCode> selectList = traceMdmQrCodeService.list(deleteTraceTransQw);
        if (selectList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2013);
        }
        TraceMdmQrCode traceMdmQrCode = selectList.get(0);
        if (traceMdmQrCode.getSource().equals(Constant.SOURCE.CDC_RDC_LINK)) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2054);
        }
        //查询仓库出库记录
        List<TraceTrans> cdcList = this.selectTraceTransList(dnCode, Constant.USER_TYPE.USER_CDC, Constant.TRANSTYPE.OUT);
        if (cdcList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2055);
        }
        TraceTrans traceTrans = cdcList.get(0);
        if (!userCustCode.equals(traceTrans.getSapCustno())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2052);
        }
        //查询服务商出库记录
        List<TraceTrans> spList = this.selectTraceTransList(dnCode, Constant.USER_TYPE.SUER_SP, Constant.TRANSTYPE.IN);
        if (!spList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2048);
        }
        //添加记录
        cdcList.forEach(x->{
            TraceTrans traceTransBean = new TraceTrans();
            traceTransBean.setQrCode(x.getQrCode());
            traceTransBean.setSapCustno(userCustCode);
            traceTransBean.setCustName(userCustName);
            traceTransBean.setCustType(Constant.USER_TYPE.USER_CDC);
            traceTransBean.setTransType(Constant.TRANSTYPE.CDCDELETEORDER);
            traceTransBean.setTimeStamp(DateUtil.getDate());
            traceTransBean.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTransBean.setCreatedTime(new Date());
            traceTransBean.setCreatedBy(usetName);
            traceTransBean.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTransBean.setCustomerGpsId(x.getCustomerGpsId());
            traceTransBean.setVersion(0);
            traceTransBean.setBeadBarcode(x.getBeadBarcode());
            //traceTransBean.setGyDoNumber(x.getGyDoNumber());
            traceTransBean.setSkuCode(x.getSkuCode());
            traceTransBean.setLinkType(x.getLinkType());
            this.baseMapper.insertOne(traceTransBean);
        });
        this.baseMapper.delete(deleteTraceTransQw);
        TraceMdmQrCode TraceMdmQrCodeBean = new TraceMdmQrCode();
        TraceMdmQrCodeBean.setSpCode("");
        TraceMdmQrCodeBean.setGyDoNumber("");
        TraceMdmQrCodeBean.setSpName("");
        this.traceMdmQrCodeService.update(TraceMdmQrCodeBean, deleteTraceTransQw);
        return new ResponseResult();
    }

    public List<TraceTrans> selectTraceTransList(String dnCode, String custType, String transType) {
        QueryWrapper selectListQw = new QueryWrapper();
        selectListQw.eq("cust_type", custType);
        selectListQw.eq("trans_type", transType);
        selectListQw.eq("gy_do_number", dnCode);
        return this.baseMapper.selectList(selectListQw);
    }


    @Override
    public ResponseResult getRestTemplateByCustCode(GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto) throws Exception {
        JSONObject json = new JSONObject();
        List<String> orderList = new ArrayList<>();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        json.put("sapCodeSp", userCustCode);
        json.put("sapCodeRel", getRestTemplateByCustCodeDto.getSapCode());
        if(StringUtils.isBlank(getRestTemplateByCustCodeDto.getOrderStatus())){
            getRestTemplateByCustCodeDto.setOrderStatus("6");
        }
        json.put("orderStatus", getRestTemplateByCustCodeDto.getOrderStatus());
        if("6".equals(getRestTemplateByCustCodeDto.getOrderStatus())){
            json.put("orderShipmentTime", "1");
        }
        log.info("根据用户code获取订单信息传入的参数为：{}",JSON.toJSONString(json));
        JSONObject jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12683/v1/getOrderNumberList", json.toString());
        log.info("根据用户code获取用户订单信息为：{}",JSON.toJSONString(jsonObject));
        //test(json);
        if (Objects.isNull(jsonObject.get("data"))) {
            return new ResponseResult();
        }
        JSONArray retData = jsonObject.getJSONArray("data");
        List<GetOrderNumberListVo> data = JSONObject.parseArray(retData.toJSONString(), GetOrderNumberListVo.class);
        if (data.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2079);
        }
        List<String> orderNoList = data.stream().map(GetOrderNumberListVo::getOrderNo).collect(Collectors.toList());
        QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
        orderNoRecordQueryWrapper.in("order_no", orderNoList);
        orderNoRecordQueryWrapper.in("order_status", getRestTemplateByCustCodeDto.getOrderStatus());
        List<OrderNoRecord> orList = orderNoRecordService.list(orderNoRecordQueryWrapper);
        if (!orList.isEmpty()) {
            orderList = orList.stream().map(OrderNoRecord::getOrderNo).collect(Collectors.toList());
        }
        List<String> finalOrderList = orderList;
        //退单查询
        if (Constant.ORDERStATUS.ORDERStATUS_TWO.equalsIgnoreCase(getRestTemplateByCustCodeDto.getOrderStatus())) {
            log.info("getRestTemplateByCustCode+orderNoList : "+orderNoList);
            //退单过滤掉天猫订单
            data = data.stream().filter(item -> !Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(item.getOrderSource())).collect(Collectors.toList());
            log.info("整单退单过滤掉的天猫订单过滤后的订单为：{}",data);
            List<String> orderNoL = new ArrayList<>();
            QueryWrapper TraceTransQueryWrapper = new QueryWrapper();
            TraceTransQueryWrapper.in("order_no", orderNoList);
            List<TraceTrans> traceTransList = this.baseMapper.selectList(TraceTransQueryWrapper);
            if (traceTransList.isEmpty()) {
                //没有则返回空
                List<GetOrderNumberListVo> result = new ArrayList<>();
                return  new ResponseResult(result);
                // return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2089);
            }
            //orderNoMap
            Map<String, List<TraceTrans>> traceTransMap = traceTransList.stream().collect(Collectors.groupingBy(TraceTrans::getOrderNo));
            for (String key : traceTransMap.keySet()) {
                List<TraceTrans> traceTransLists = traceTransMap.get(key);
                List<TraceTrans> custTypeList = traceTransLists.stream().filter(item -> Constant.USER_TYPE.SUER_RETAILER.equals(item.getCustType())).collect(Collectors.toList());
                if (custTypeList.isEmpty()) {
                    orderNoL.add(key);
                }
            }
            List<GetOrderNumberListVo> data_ = data.stream().filter(item -> orderNoL.contains(item.getOrderNo())).collect(Collectors.toList());
            if (data_.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2096);
            }
            List<GetOrderNumberListVo> data__ = data_.stream().filter(item -> !finalOrderList.contains(item.getOrderNo())).collect(Collectors.toList());
            if (data__.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2096);
            }
            //查询订单对应半分比
            List<String> oList = data__.stream().map(x -> x.getOrderNo()).collect(Collectors.toList());
            List<TransVo> allTransVo = this.baseMapper.getAllTransVo(oList,Constant.ORDERCATEGORY.GY);
            if(!allTransVo.isEmpty()){
                Map<String, Integer> oMap = allTransVo.stream().collect(Collectors.toMap(x -> x.getOrderNo(), x -> x.getSkuNum()));
                for(GetOrderNumberListVo getOrderNumberListVo : data__){
                    Integer skuNum = oMap.get(getOrderNumberListVo.getOrderNo());
                    if(!Objects.isNull(skuNum)){
                        getOrderNumberListVo.setSkuNum(skuNum.toString());
                    }
                }
            }
            return new ResponseResult(data__);
        }else{
            //出库查询
            List<GetOrderNumberListVo> data_ = data.stream().filter(item -> !finalOrderList.contains(item.getOrderNo())).collect(Collectors.toList());
            if (data_.isEmpty()) {
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2079);
            }
            //查询订单对应半分比
            List<String> oList = data_.stream().map(x -> x.getOrderNo()).collect(Collectors.toList());
            List<TransVo> allTransVo = this.baseMapper.getAllTransVo(oList,Constant.ORDERCATEGORY.GY);
            if(!allTransVo.isEmpty()){
                Map<String, Integer> oMap = allTransVo.stream().collect(Collectors.toMap(x -> x.getOrderNo(), x -> x.getSkuNum()));
                for(GetOrderNumberListVo getOrderNumberListVo : data_){
                    Integer skuNum = oMap.get(getOrderNumberListVo.getOrderNo());
                    if(!Objects.isNull(skuNum)){
                        getOrderNumberListVo.setSkuNum(skuNum.toString());
                    }
                }
            }
            //缓存查询
            getCacheDraftData(data_, oList);
            return new ResponseResult(data_);
        }
    }

    void test(JSONObject json) throws Exception {
        json.clear();
        json.put("orderNo", "T221027145353938362814");
        JSONObject resultTM = HttpClientUtils.doPost(httpClientUrl + "/api/order/12684/v1/getOrderByorderNo", json.toString());
        log.info("天猫返回信息：{}",resultTM);
    }

    /**
     *@description 获取缓存中的数据
     *@params  [data_, oList]
     *@return  void
     */
    private void getCacheDraftData(List<GetOrderNumberListVo> data_, List<String> oList) {
        List<TransVo> draftAllTransVo = this.baseMapper.getDraftAllTransVo(oList, Constant.ORDERCATEGORY.GY);
        if(!draftAllTransVo.isEmpty()){
            Map<String, Integer> oMap = draftAllTransVo.stream().collect(Collectors.toMap(x -> x.getOrderNo(), x -> x.getSkuNum()));
            for(GetOrderNumberListVo getOrderNumberListVo : data_){
                Integer skuNum = oMap.get(getOrderNumberListVo.getOrderNo());
                if(!Objects.isNull(skuNum)){
                    String skuAllNum = String.valueOf(getOrderNumberListVo.getSkuNum() == null ? skuNum: Integer.valueOf(getOrderNumberListVo.getSkuNum()) + skuNum);
                    getOrderNumberListVo.setSkuNum(skuAllNum);
                }
            }
        }
    }

    @Override
    public ResponseResult getRestTemplateByOrderCode(GetRestTemplateByOrderCodeDto getRestTemplateByOrderCodeDto) throws Exception {
        JSONObject json = new JSONObject();
        List<String> qrList = new ArrayList<>();
        Map<String,Object> responserMap = new HashMap<>();
        json.put("orderId", getRestTemplateByOrderCodeDto.getOrderId());
        JSONObject jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12684/v1/getOrderList", json.toString());
        if (Objects.isNull(jsonObject.get("data"))) {
            return new ResponseResult();
        }
        JSONArray retData = jsonObject.getJSONArray("data");
        List<TraceVo> body = JSONObject.parseArray(retData.toJSONString(), TraceVo.class);
        log.info("TraceTransServiceImpl-getRestTemplateByOrderCode 返回： " + body);
        List<ScanDataVo> traceTrans = this.baseMapper.queryOrderScanDataByTypes(getRestTemplateByOrderCodeDto.getOrderNo(), Constant.TRANSTYPE.OUT, Constant.USER_TYPE.SUER_SP);
        QueryWrapper tQueryWrapper = new QueryWrapper();
        tQueryWrapper.in("order_no", getRestTemplateByOrderCodeDto.getOrderNo());
        tQueryWrapper.eq("trans_type", Constant.TRANSTYPE.OUT);
        tQueryWrapper.eq("cust_type", Constant.USER_TYPE.SUER_SP);
        List<TraceTrans> tList = this.baseMapper.selectList(tQueryWrapper);
        responserMap.put("qrList",null);
        if(!tList.isEmpty()){
            qrList = tList.stream().map(TraceTrans::getQrCode).collect(Collectors.toList());
            responserMap.put("qrList",qrList);
        }
        body.forEach(x -> {
            TraceVo x1 = x;
            traceTrans.forEach(t -> {
                ScanDataVo t1 = t;
                if (x1.getProdCode().equals(t1.getSkuCode())) {
                    x1.setSkuNum(t1.getSkuNum());
                }
            });
            x.setOrder(0);
            if (x.getQuantity().equals(x.getSkuNum())) {
                x.setOrder(1);
            }
        });
        // 加载缓存信息
        if (loadCacheQrCodeSp(getRestTemplateByOrderCodeDto, responserMap, body)){
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2116);
        }
        List<TraceVo> body_ = body.stream().sorted(Comparator.comparing(TraceVo::getOrder).thenComparing(Comparator.comparing(TraceVo::getProdCode))).collect(Collectors.toList());
        responserMap.put("orderList",body_);
        return new ResponseResult(responserMap);
    }

    /**
     *  加载用户扫过的二维码条形码信息
     * @param getRestTemplateByOrderCodeDto
     * @param responserMap
     * @param body
     * @return
     */
    private boolean loadCacheQrCodeSp(GetRestTemplateByOrderCodeDto getRestTemplateByOrderCodeDto, Map<String, Object> responserMap, List<TraceVo> body) {
        //根据订单号查询出扫描的记录信息
        log.info("通过订单号查询缓存信息传入的参数为：{}",getRestTemplateByOrderCodeDto);
        List<TraceTrans> cacheTraceTransList = this.baseMapper.selectList(Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getOrderNo, getRestTemplateByOrderCodeDto.getOrderNo())
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT)
                .eq(TraceTrans::getCustType, Constant.USER_TYPE.SUER_SP));
        log.info("通过订单号查询缓存信息获取的记录信息为：{}",cacheTraceTransList);
        List<CheckInAndOutVo> qrCodeList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(cacheTraceTransList)){
            for (TraceTrans trans : cacheTraceTransList) {
                CheckInAndOutVo checkInAndOutVo = new CheckInAndOutVo();
                checkInAndOutVo.setQrCode(trans.getQrCode());
                checkInAndOutVo.setBarCode(trans.getBeadBarcode());
                checkInAndOutVo.setSkuCode(trans.getSkuCode());
                //二维码和条形码数据加载
                TraceMdmProduct traceMdmProduct = iTraceMdmProductService.getOne(Wrappers.<TraceMdmProduct>lambdaQuery().eq(TraceMdmProduct::getProdCode,trans.getSkuCode()));
                if(traceMdmProduct == null){
                    return true;
                }
                checkInAndOutVo.setProdName(traceMdmProduct.getProdName());
                //先从hash表中取值，有则返回路径无则查标签表
                TraceMdmQrCodeHash traceMdmQrCodeHash = iTraceMdmQrCodeHashService.getOne(Wrappers.<TraceMdmQrCodeHash>lambdaQuery().eq(TraceMdmQrCodeHash::getQrCode,trans.getQrCode()));
                if(traceMdmQrCodeHash != null){
                    checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q="+traceMdmQrCodeHash.getVersion()+"!"+"10"+"!"+traceMdmQrCodeHash.getSaleCountry()+"!"+traceMdmQrCodeHash.getQrCode()+"!"+traceMdmQrCodeHash.getHash());
                }else{
                    QueryWrapper queryWrapper = new QueryWrapper();
                    queryWrapper.eq("qr_code", trans.getQrCode());
                    queryWrapper.eq("source", Constant.SOURCE.CDC_RDC_LINK);
                    List<TraceMdmQrCode> traceMdmQrCodeList = traceMdmQrCodeService.list(queryWrapper);
                    log.info("==####缓存加载，来源为cdc_rdc_link（外运）的条码二维码绑定数据为，traceMdmQrCodeList："+ com.winchannel.traceability.commons.util.JsonUtil.toJSONString(traceMdmQrCodeList));
                    if(CollectionUtils.isNotEmpty(traceMdmQrCodeList)){
                        //二维码、条形码主数据不存在，先临时构造一个
                        checkInAndOutVo.setCompletelyQrCode("https://qr.goodyear.com.cn/qr?q="+"01"+"!"+"10"+"!"+"CHN"+"!"+trans.getQrCode()+"!"+getRandom());
                        log.info("==####来源为cdc_rdc_link（外运），缓存中二维码、条形码在主数据是否存在不校验！qrCode:"+trans.getQrCode());
                    }else{
                        LambdaQueryWrapper<TraceLableQrcode> traceLableQrcodeQueryWrapper = new LambdaQueryWrapper<>();
                        traceLableQrcodeQueryWrapper.eq(TraceLableQrcode::getInterceptQrCode,trans.getQrCode());
                        traceLableQrcodeQueryWrapper.orderByDesc(Base::getId);
                        List<TraceLableQrcode> traceLableQrcodeList = traceLableQrcodeService.list(traceLableQrcodeQueryWrapper);
                        if(!org.springframework.util.CollectionUtils.isEmpty(traceLableQrcodeList)){
                            TraceLableQrcode traceLableQrcode = traceLableQrcodeList.get(0);
                            checkInAndOutVo.setCompletelyQrCode(traceLableQrcode.getQrCode());
                        }else{
                            return true;
                        }
                    }
                }
                checkInAndOutVo.setTransId(trans.getTransId());
                qrCodeList.add(checkInAndOutVo);
            }
            //若出库完则不再加载缓存信息
            for (TraceVo traceVo : body) {
                //订单不是1的则是没有扫完因此需要进行计算（之前已确认的和缓存中的）
                if(traceVo.getOrder() != 1){
                    String prodCode = traceVo.getProdCode();
                    long drawCount = cacheTraceTransList.stream().filter(cache -> Objects.equals(cache.getSkuCode(), prodCode)).distinct().count();
                    traceVo.setSkuNum(String.valueOf( (Long.valueOf(traceVo.getSkuNum())+drawCount) ));

                }
            }
            //判断数量是否大于每个skucode总数量若大于则删除，不正经
            deleteOrderCacheRraftData(body, qrCodeList);
            responserMap.put("qrListCache",qrCodeList);
        }else{
            responserMap.put("qrListCache",qrCodeList);
        }
        return false;
    }

    /**
     * 删除订单详情超额的缓存逻辑
     * @param body
     * @param qrCodeList
     */
    private void deleteOrderCacheRraftData(List<TraceVo> body, List<CheckInAndOutVo> qrCodeList) {
        for (TraceVo traceVo : body) {
            //订单不是1的则是没有扫完因此需要进行计算（之前已确认的和缓存中的）
            if(traceVo.getOrder() != 1){
                String prodCode = traceVo.getProdCode();
                //判断数量是否大于每个skucode总数量
                // 总数
                Integer  skuNum = StringUtils.isNotBlank(traceVo.getQuantity()) ?  Integer.valueOf(traceVo.getQuantity()) : 0;
                // 已扫
                Integer  skuNums = StringUtils.isNotBlank(traceVo.getSkuNum()) ?  Integer.valueOf(traceVo.getSkuNum()) : 0;
                if(skuNums > skuNum ){
                    log.info("因异常网络原因造成超额数据，删除缓存信息，删除的sku相关信息为：{}",traceVo);
                    //超额数据
                    int moreNum = skuNums - skuNum;
                    if(!org.springframework.util.CollectionUtils.isEmpty(qrCodeList) ){
                        //降序排序
                        List<CheckInAndOutVo> qrcodeCacheList = qrCodeList.stream().filter(qr -> Objects.equals(qr.getSkuCode(), prodCode))
                                .sorted(Comparator.comparing(CheckInAndOutVo::getTransId,Comparator.reverseOrder()))
                                .collect(Collectors.toList());
                        if(!org.springframework.util.CollectionUtils.isEmpty(qrcodeCacheList) && moreNum <= qrcodeCacheList.size()){
                            //降序排序的因此移除0到多余的数据
                            for(int i =0 ; i < moreNum; i++ ){
                                CheckInAndOutVo deleteTransIdObject = qrcodeCacheList.get(i);
                                traceTransMapper.deleteById(deleteTransIdObject.getTransId());
                                qrCodeList.remove(deleteTransIdObject);
                                log.info("因异常网络原因造成超额数据，删除缓存信息，删除的缓存信息为为：{}",deleteTransIdObject);
                            }
                            traceVo.setSkuNum(traceVo.getQuantity());
                        }

                    }
                }
            }
        }
    }


    @Override
    public ResponseResult spDelectTraceTrans(GetDnCodeListDto getDnCodeListDto) throws JsonProcessingException {
        String dnCode = getDnCodeListDto.getDnCode();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        String userName = UserUtil.getUserData().getUser().getName();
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
        QueryWrapper deleteQrQw = new QueryWrapper();
        deleteQrQw.eq("gy_do_number", dnCode);
        deleteQrQw.eq("source", Constant.SOURCE.SP_SHIP);
        List<TraceMdmQrCode> selectList = traceMdmQrCodeService.list(deleteQrQw);
        if (selectList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2013);
        }
        //查询服务商出库记录
        List<TraceTrans> cdcList = this.selectTraceTransList(dnCode, Constant.USER_TYPE.SUER_SP, Constant.TRANSTYPE.SPOUT);
        if (cdcList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2055);
        }
        TraceMdmQrCode traceMdmQrCode = selectList.get(0);
        if (!userCustCode.equals(traceMdmQrCode.getSpCode())) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2052);
        }
        //查询服务商入库记录
        List<TraceTrans> spList = this.selectTraceTransList(dnCode, Constant.USER_TYPE.SUER_SP, Constant.TRANSTYPE.IN);
        if (!spList.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2048);
        }
        cdcList.forEach(x->{
            this.baseMapper.deleteById(x.getTransId());
            //删除转库单服务商一致的转库条码信息
            iSpoutTraceTransService.remove(Wrappers.<SpoutTraceTrans>lambdaQuery().eq(SpoutTraceTrans::getBeadBarcode,x.getBeadBarcode()).eq(SpoutTraceTrans::getSapCustno,x.getSapCustno()));
            //添加服务商删单记录记录
            TraceTrans traceTrans_ = new TraceTrans();
            traceTrans_.setQrCode(x.getQrCode());
            traceTrans_.setSapCustno(userCustCode);
            traceTrans_.setCustName(userName);
            traceTrans_.setCustType(Constant.USER_TYPE.SUER_SP);
            traceTrans_.setTransType(Constant.TRANSTYPE.SPDELETEORDER);
            traceTrans_.setTimeStamp(DateUtil.getDate());
            traceTrans_.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans_.setCreatedTime(new Date());
            traceTrans_.setCreatedBy(userName);
            traceTrans_.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTrans_.setCustomerGpsId(x.getCustomerGpsId());
            traceTrans_.setVersion(0);
            traceTrans_.setBeadBarcode(x.getBeadBarcode());
            traceTrans_.setGyDoNumber(x.getGyDoNumber());
            traceTrans_.setSkuCode(traceMdmQrCode.getSkuCode());
            traceTrans_.setLinkType(Constant.LINKTYPE.SPTOSP);
            this.baseMapper.insert(traceTrans_);
            //添加自动入库记录
            TraceTrans traceTrans = new TraceTrans();
            traceTrans.setQrCode(x.getQrCode());
            traceTrans.setSapCustno(userCustCode);
            traceTrans.setCustName(userName);
            traceTrans.setCustType(Constant.USER_TYPE.SUER_SP);
            traceTrans.setTransType(Constant.TRANSTYPE.IN);
            traceTrans.setTimeStamp(DateUtil.getDate());
            traceTrans.setTimeZone(Constant.TIMEZONE.CHINA);
            traceTrans.setCreatedTime(new Date());
            traceTrans.setCreatedBy(userName);
            traceTrans.setIsDeleted(Constant.IS_DELETED.NOT_DELETED);
            traceTrans.setCustomerGpsId(x.getCustomerGpsId());
            traceTrans.setVersion(0);
            traceTrans.setBeadBarcode(x.getBeadBarcode());
            traceTrans.setGyDoNumber(x.getGyDoNumber());
            traceTrans.setSkuCode(traceMdmQrCode.getSkuCode());
            traceTrans.setLinkType(Constant.LINKTYPE.SPTOSP);
            this.baseMapper.insert(traceTrans);
        });
        return new ResponseResult();
    }

    @Override
    public int customUpdateById(TraceTrans trans) {
        return this.baseMapper.customUpdateById(trans);
    }

    @Override
    public int insertOne(TraceTrans traceTransBean) {
        return this.baseMapper.insertOne(traceTransBean);
    }

    @Override
    public ResponseResult selectListByBarCode(GetSelectBindingDto getSelectBindingDto) {
        List<TraceTransVo> list= this.baseMapper.selectListByBarCode(getSelectBindingDto.getBarCode());
        list.forEach(ls->{
            if (!Objects.isNull(ls.getOrderNo()) && ls.getTransType().equals("return")){
                ls.setStoreName(this.getStoreInfoByhttp(ls.getOrderNo()));
            }
        });
        return new ResponseResult(list);
    }

    @Override
    public Map<String, String> getTraceTransByStatistics(DataStatisticsDto dataStatisticsDto) throws JsonProcessingException{
        if (StringUtils.isNotBlank(dataStatisticsDto.getSpName())) {
            dataStatisticsDto.setSpName(dataStatisticsDto.getSpName() + "%");
        }
        if (StringUtils.isNotBlank(dataStatisticsDto.getRtlInFactoryName())) {
            dataStatisticsDto.setRtlInFactoryName(dataStatisticsDto.getRtlInFactoryName() + "%");
        }
        String spCodeList =null;
        UserUtilVo userData = UserUtil.getUserData();
        User user = userData.getUser();
        if(!Constant.USER_TYPE.USER_ADMIN.equalsIgnoreCase(user.getType())){
            spCodeList = TypeUtil.listToString(userData.getUserDataPermission());
        }
        List<TraceTransVo> list = this.baseMapper.getTraceTransByStatistics(dataStatisticsDto,spCodeList);
        //赋值门店名称
        this.batchStoreInfoByhttp(list);
        Map<String,String> map = null;
        if (!list.isEmpty()){
            map = new HashMap<String,String>();
            for (TraceTransVo vo:list){
                StringBuffer sb = new StringBuffer();
                sb.append(vo.getTimeStamp()).append("_【");
                sb.append(vo.getTransTypeName());
                sb.append("】_");
                if (!Objects.isNull(vo.getOrderNo()) && vo.getTransType().equals("return"))
                    sb.append(vo.getStoreName());
                else
                    sb.append(vo.getCustName());

                if (map.containsKey(vo.getBeadBarcode())){
                    String temp = map.get(vo.getBeadBarcode());
                    temp = temp + String.valueOf((char)(10));
                    temp = temp +sb.toString();
                    map.put(vo.getBeadBarcode(),temp);
                }else{
                    map.put(vo.getBeadBarcode(),sb.toString());
                }
            }
        }
        return map;
    }


    /**
     * 通过订单号查询门店名称
     * @param orderNo
     * @return 门店名称
     */
    private String getStoreInfoByhttp(String orderNo){
        JSONObject json = new JSONObject();
        json.put("orderNo", Arrays.asList(orderNo));
        JSONObject jsonObject = null;
        try {
            jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12686/v1/getOrderData", json.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!Objects.isNull(jsonObject.get("data")) && "1".equals(jsonObject.getString("subCode"))) {
            JSONArray retData = jsonObject.getJSONArray("data");
            JSONObject retarrData =retData.size()>0? JSON.parseObject(String.valueOf(retData.get(0))):null;
            if (Objects.isNull(retarrData)) return "";
            return retarrData.getString("storeName");
        }
        return "";
    }

    /**
     * 通过订单号集合查询门店名称
     * @param list
     * @return 门店名称
     */
    private List<TraceTransVo> batchStoreInfoByhttp(List<TraceTransVo> list){
        if (list.isEmpty()|| Objects.isNull(list)) return null;
        List<String> orderList = list.stream().map(TraceTransVo::getOrderNo).collect(Collectors.toList())
                .stream().distinct().collect(Collectors.toList()).stream().filter(odl-> !StringUtils.isEmpty(odl)).collect(Collectors.toList());
        JSONObject json = new JSONObject();
        json.put("orderNo", orderList);
        JSONObject jsonObject = null;
        try {
            jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12686/v1/getOrderData", json.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!Objects.isNull(jsonObject.get("data")) && "1".equals(jsonObject.getString("subCode"))) {
            JSONArray retData = jsonObject.getJSONArray("data");
            retData.stream().forEach(jsonobejct->{
                JSONObject js = JSONObject.parseObject(String.valueOf(jsonobejct));
                list.forEach(ls->{
                    if (js.getString("orderNo").equals(ls.getOrderNo())) ls.setStoreName(js.getString("storeName"));
                });
            });
        }
        return list;
    }

    @Override
    public ResponseResult getPrintList(GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto) throws Exception {
        JSONObject json = new JSONObject();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        if(Constant.ORDERCATEGORY.GY.equals(getRestTemplateByCustCodeDto.getOrderCategory())){
            log.info("==####扫码枪标签打印，当前登录角色为经销商角色，orderCategory:{},userCustCode:{}",getRestTemplateByCustCodeDto.getOrderCategory(),userCustCode);
            //经销商角色
            json.put("sapCodeSp", userCustCode);
        }else{
            log.info("==####扫码枪标签打印，当前登录角色为非经销商角色，orderCategory:{},userCustCode:{}",getRestTemplateByCustCodeDto.getOrderCategory(),userCustCode);
            //长尾仓库角色
            json.put("cdcCode", userCustCode);
            if(StringUtils.isNotBlank(getRestTemplateByCustCodeDto.getOrderCategory())){
                json.put("orderCategory",getRestTemplateByCustCodeDto.getOrderCategory());
            }
        }
        json.put("sapCodeRel", getRestTemplateByCustCodeDto.getSapCode());
        //过滤京东订单标识
        json.put("orderSourceSign", "1");
        if (StringUtils.isBlank(getRestTemplateByCustCodeDto.getOrderStatus())) {
            getRestTemplateByCustCodeDto.setOrderStatus("6");
        }
        json.put("orderStatus", getRestTemplateByCustCodeDto.getOrderStatus());
        json.put("orderShipmentTime", "1");
        log.info("==####根据用户code获取打印订单信息传入的参数为：{}",JSON.toJSONString(json));
        JSONObject jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12683/v1/getOrderNumberList", json.toString());
        log.info("根据用户code获取打印订单信息为：{}",JSON.toJSONString(jsonObject));

        if (Objects.isNull(jsonObject.get("data"))) {
            return new ResponseResult();
        }
        JSONArray retData = jsonObject.getJSONArray("data");
        List<GetOrderNumberListVo> data = JSONObject.parseArray(retData.toJSONString(), GetOrderNumberListVo.class);
        if (data.isEmpty()) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2079);
        }

        //标签打印列表，对应订单来源为天猫 去除DO单号为空的订单数据
        List<GetOrderNumberListVo> orderNumberListVoList = new ArrayList<>();
        for(GetOrderNumberListVo orderNumberListVo:data){
            if((Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(orderNumberListVo.getOrderSource()) ||Constant.RTMORDER_SOURCE.TMCAR.equalsIgnoreCase(orderNumberListVo.getOrderSource()))
                    && StringUtils.isBlank(orderNumberListVo.getRtmDelivVbeln())){
                log.info("==####标签打印列表查询，天猫/天猫养车订单:{},Do单号为空，直接从列表中去除！",orderNumberListVo.getOrderNo());
                continue;
            }
            orderNumberListVoList.add(orderNumberListVo);
        }
        data = orderNumberListVoList;

        //查询订单对应半分比
        List<String> oList = data.stream().map(x -> x.getOrderNo()).collect(Collectors.toList());
        List<TransVo> allTransVo = this.baseMapper.getAllTransVo(oList,getRestTemplateByCustCodeDto.getOrderCategory());
        Map<String, Integer> oMap = allTransVo.stream().collect(Collectors.toMap(x -> x.getOrderNo(), x -> x.getSkuNum()));
        //查询订单是否打印过
        QueryWrapper<OrderNoSign> orderNoSignQueryWrapper = new QueryWrapper();
        orderNoSignQueryWrapper.in("order_no", oList);
        List<OrderNoSign> orderNoSignList = this.orderNoSignService.list(orderNoSignQueryWrapper);
        Map<String, String> orderNoSignMap = orderNoSignList.stream().collect(Collectors.toMap(x -> x.getOrderNo(), x -> x.getOrderNo()));
        for (GetOrderNumberListVo getOrderNumberListVo : data) {
            getOrderNumberListVo.setOrder(0);
            Integer skuNum = oMap.get(getOrderNumberListVo.getOrderNo());
            String printType = orderNoSignMap.get(getOrderNumberListVo.getOrderNo());
            if(StringUtils.isNotBlank(printType)){
                getOrderNumberListVo.setPrintType(Constant.PRINTTYPE.PRINTTYPEYES);
            }
            if (!Objects.isNull(skuNum)) {
                getOrderNumberListVo.setSkuNum(skuNum.toString());
            }
            if (getOrderNumberListVo.getSkuNum().equals(getOrderNumberListVo.getQuantity())) {
                getOrderNumberListVo.setOrder(2);
            } else {
                if (!"0".equals(getOrderNumberListVo.getSkuNum())) {
                    getOrderNumberListVo.setOrder(1);
                }
            }
        }
        List<GetOrderNumberListVo> collect = data.stream().sorted(Comparator.comparing(GetOrderNumberListVo::getOrder).reversed().thenComparing(Comparator.comparing(GetOrderNumberListVo::getOrderNo).reversed())).collect(Collectors.toList());
        return new ResponseResult(collect);
    }

    @Override
    public List<TraceSpTransferRecord> getTraceSpTransferRecord(String refreshType,List<String> list) {
        return this.baseMapper.getTraceSpTransferRecord(refreshType,list);
    }

    @Override
    public ResponseResult deleteDraftQrCodeTraceTransData(CheckInAndOutDto checkInAndOut) throws Exception {
        log.info("删除缓存中的数据传入的参数为：{}",checkInAndOut);
        if(checkInAndOut == null || (StringUtils.isBlank(checkInAndOut.getQrCode()) && StringUtils.isBlank(checkInAndOut.getBarCode())) ){
            return ResponseResult.error("参数有误");
        }
        //CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        //String userCustCode = infoBean.getCustCode(); .eq(TraceTrans::getSapCustno,userCustCode)
        LambdaQueryWrapper<TraceTrans> queryWrapper = Wrappers.<TraceTrans>lambdaQuery()
                .eq(TraceTrans::getTransType, Constant.TRANSTYPE.DRAFT);
        if(StringUtils.isNotBlank(checkInAndOut.getDnCode())){
            queryWrapper.eq(TraceTrans::getGyDoNumber,checkInAndOut.getDnCode());
        }
        if(StringUtils.isNotBlank(checkInAndOut.getOrderNo())){
            queryWrapper.eq(TraceTrans::getOrderNo,checkInAndOut.getOrderNo());
        }
        if(StringUtils.isNotBlank(checkInAndOut.getQrCode())){
            //校验是否是全量数据还是已经截取成功的数据
            if(checkInAndOut.getQrCode().contains("!")){
                List<String> qrCodeList = Arrays.asList(checkInAndOut.getQrCode().split("!"));
                log.info("删除缓存中的数据全量二维码分离的值为:{}",qrCodeList);
                queryWrapper.eq(TraceTrans::getQrCode,qrCodeList.get(3));
            }else{
                queryWrapper.eq(TraceTrans::getQrCode,checkInAndOut.getQrCode());
            }
        }
        if(StringUtils.isNotBlank(checkInAndOut.getBarCode())){
            queryWrapper.eq(TraceTrans::getBeadBarcode,checkInAndOut.getBarCode());
        }
        traceTransMapper.realDelete(queryWrapper);
        return ResponseResult.seccess();
    }

    @Override
    public ResponseResult getReturnGoodsByCustCode(GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto) throws Exception {
        List<GetOrderNumberListVo> emptyResult = new ArrayList<>();
        JSONObject json = new JSONObject();
        List<String> orderList = new ArrayList<>();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        json.put("sapCodeSp", userCustCode);
        json.put("sapCodeRel", getRestTemplateByCustCodeDto.getSapCode());
        //默认查询取消单
        if(StringUtils.isBlank(getRestTemplateByCustCodeDto.getOrderStatus())){
            getRestTemplateByCustCodeDto.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        }
        json.put("orderStatus", getRestTemplateByCustCodeDto.getOrderStatus());
        if (StringUtils.equals(getRestTemplateByCustCodeDto.getReturnType(),"2")){
            //整单退货 过滤天猫订单
            json.put("filterOrderSource", Constant.RTMORDER_SOURCE.TM);
        }
        log.info("根据用户code获取当前登陆的取消订单信息传入的参数为：{}",JSON.toJSONString(json));
        JSONObject jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12683/v1/getOrderNumberList", json.toString());
        log.info("根据用户code获取当前登陆的取消订单信息为：{}",JSON.toJSONString(jsonObject));
        if (Objects.isNull(jsonObject.get("data"))) {
            return new ResponseResult();
        }
        JSONArray retData = jsonObject.getJSONArray("data");
        List<GetOrderNumberListVo> data = JSONObject.parseArray(retData.toJSONString(), GetOrderNumberListVo.class);
        if (data.isEmpty()) {
            return new ResponseResult(emptyResult);
            //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2079);
        }
        log.info("获取当前用户:{}的数据量订单为：{}",userCustCode,data.size());
        //订单条件过滤
        if(StringUtils.isNotBlank(getRestTemplateByCustCodeDto.getOrderNo())){
            data = data.stream().filter(order -> Objects.equals(order.getOrderNo(),getRestTemplateByCustCodeDto.getOrderNo())).collect(Collectors.toList());
        }
        if (data.isEmpty()) {
            return new ResponseResult(emptyResult);
            //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2079);
        }
        //仅处理天猫订单
        List<GetOrderNumberListVo> tmOrderList = data.stream().filter(order -> Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(order.getOrderSource())).collect(Collectors.toList());
        if(!CollectionUtils.isEmpty(tmOrderList)){
            //判断订单是否出库,若出库则赋值1不出库则赋值2
            for (GetOrderNumberListVo getOrderNumberListVo : tmOrderList) {
                String orderNo = getOrderNumberListVo.getOrderNo();
                Integer outCount = traceTransMapper.selectCount(Wrappers.<TraceTrans>lambdaQuery().eq(TraceTrans::getOrderNo, orderNo).eq(TraceTrans::getTransType, Constant.TRANSTYPE.OUT));
                if(outCount>0){
                    getOrderNumberListVo.setSpOutboundStatus("1");
                }else{
                    getOrderNumberListVo.setSpOutboundStatus("2");
                }
            }
            // 区分整单还是逐条退货
            if("1".equalsIgnoreCase(getRestTemplateByCustCodeDto.getReturnType())){
                // 逐条退单
                //过滤没有扫码出库的
                List<String> notScanorderNoList = tmOrderList.stream().filter(order -> "2".equalsIgnoreCase(order.getSpOutboundStatus())).map(ord -> ord.getOrderNo()).collect(Collectors.toList());
                if(!CollectionUtils.isEmpty(notScanorderNoList)){
                    data = data.stream().filter(order -> !notScanorderNoList.contains(order.getOrderNo())).collect(Collectors.toList());
                }
            }else if("2".equalsIgnoreCase(getRestTemplateByCustCodeDto.getReturnType())){
                // 整体退单
                List<String> scanorderNoList = tmOrderList.stream().filter(order -> "1".equalsIgnoreCase(order.getSpOutboundStatus())).map(ord -> ord.getOrderNo()).collect(Collectors.toList());
                if(!CollectionUtils.isEmpty(scanorderNoList)){
                    data = data.stream().filter(order -> !scanorderNoList.contains(order.getOrderNo())).collect(Collectors.toList());
                }
            }else{
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "退货类型：1：逐条退单；2整体退单(二选一)");
            }
            if (CollectionUtils.isEmpty(data)) {
                return new ResponseResult(emptyResult);
                //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2079);
            }
        }
        List<String> orderNoList = data.stream().map(GetOrderNumberListVo::getOrderNo).collect(Collectors.toList());
        QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
        orderNoRecordQueryWrapper.in("order_no", orderNoList);
        if(StringUtils.isNotBlank(getRestTemplateByCustCodeDto.getOrderStatus())){
            orderNoRecordQueryWrapper.in("order_status", Arrays.asList(getRestTemplateByCustCodeDto.getOrderStatus()));
        }
        List<OrderNoRecord> orList = orderNoRecordService.list(orderNoRecordQueryWrapper);
        if (!orList.isEmpty()) {
            orderList = orList.stream().map(OrderNoRecord::getOrderNo).collect(Collectors.toList());
        }
        //已退单数据集合
        List<String> finalOrderList = orderList;
        //退单查询
        if (Constant.ORDERStATUS.ORDERStATUS_TWO.equalsIgnoreCase(getRestTemplateByCustCodeDto.getOrderStatus())) {
            log.info("getReturnGoodsByCustCode+orderNoList : "+orderNoList);
            // 门店数据不存在的集合
            List<String> orderNoL = new ArrayList<>();
            QueryWrapper TraceTransQueryWrapper = new QueryWrapper();
            TraceTransQueryWrapper.in("order_no", orderNoList);
            List<TraceTrans> traceTransList = this.baseMapper.selectList(TraceTransQueryWrapper);
            if (traceTransList.isEmpty()) {
                //判断整单，整单包含天猫订单没出库的订单
                if("2".equalsIgnoreCase(getRestTemplateByCustCodeDto.getReturnType())){
                    List<GetOrderNumberListVo> tmList = data.stream().filter(order -> Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(order.getOrderSource())).collect(Collectors.toList());
                    if(CollectionUtils.isEmpty(tmList)){
                        //没有则返回空
                        return  new ResponseResult(emptyResult);
                    }
                }else{
                    //逐条取消没有则返回空
                    //List<GetOrderNumberListVo> result = new ArrayList<>();
                    return  new ResponseResult(emptyResult);
                }
            }else{
                //天猫的数据
                //List<TraceTrans> tmTransList = traceTransList.stream().filter(order -> Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(order.getOrderNo().substring(0, 1))).collect(Collectors.toList());
                //非天猫数据
                List<TraceTrans> otherTransList = traceTransList.stream().filter(order -> !Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(order.getOrderNo().substring(0, 1))).collect(Collectors.toList());
                //判断整单，整单包含天猫订单没出库的订单
                //判断普通订单（非天猫订单）
                Map<String, List<TraceTrans>> traceTransMap = otherTransList.stream().collect(Collectors.groupingBy(TraceTrans::getOrderNo));
                for (String key : traceTransMap.keySet()) {
                    List<TraceTrans> traceTransLists = traceTransMap.get(key);
                    List<TraceTrans> custTypeList = traceTransLists.stream().filter(item -> Constant.USER_TYPE.SUER_RETAILER.equals(item.getCustType())).collect(Collectors.toList());
                    if (custTypeList.isEmpty()) {
                        orderNoL.add(key);
                    }
                }
                //获取天猫订单，没有出库的记录
                List<GetOrderNumberListVo> tmDataList = data.stream().filter(item -> Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(item.getOrderSource())).collect(Collectors.toList());
                List<GetOrderNumberListVo> data_other = data.stream().filter(item -> orderNoL.contains(item.getOrderNo())).collect(Collectors.toList());
                if (data_other.isEmpty()) {
                    if(CollectionUtils.isEmpty(tmDataList)){
                        return new ResponseResult(emptyResult);
                        //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2096);
                    }else{
                        data = tmDataList;
                    }
                }else{
                    if(CollectionUtils.isEmpty(tmDataList)){
                        data = data_other;
                    }else{
                        data_other.addAll(tmDataList);
                        data = data_other;
                    }
                }
                    //orderNoMap
                /*Map<String, List<TraceTrans>> traceTransMap = traceTransList.stream().collect(Collectors.groupingBy(TraceTrans::getOrderNo));
                for (String key : traceTransMap.keySet()) {
                    List<TraceTrans> traceTransLists = traceTransMap.get(key);
                    List<TraceTrans> custTypeList = traceTransLists.stream().filter(item -> Constant.USER_TYPE.SUER_RETAILER.equals(item.getCustType())).collect(Collectors.toList());
                    if (custTypeList.isEmpty()) {
                        orderNoL.add(key);
                    }
                }
                data = data.stream().filter(item -> orderNoL.contains(item.getOrderNo())).collect(Collectors.toList());
                if (data.isEmpty()) {
                    return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2096);
                }*/
            }
            //过滤已退单
            List<GetOrderNumberListVo> data__ = data.stream().filter(item -> !finalOrderList.contains(item.getOrderNo())).collect(Collectors.toList());
            if (data__.isEmpty()) {
                return new ResponseResult(emptyResult);
                //return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2096);
            }
            //查询订单对应半分比
            List<String> oList = data__.stream().map(x -> x.getOrderNo()).collect(Collectors.toList());
             //查询退单的数据,并将已退单的数据放到已扫中(退单的数据包含缓存)
            List<TransVo> allTransVo = this.baseMapper.getOutAndReturnDraftReutrnGoodsTransVo(oList,Constant.ORDERCATEGORY.GY);
            if(!allTransVo.isEmpty()){
                Map<String, Integer> oMap = allTransVo.stream().collect(Collectors.toMap(x -> x.getOrderNo(), x -> x.getSkuNum()));
                for(GetOrderNumberListVo getOrderNumberListVo : data__){
                    Integer skuNum = oMap.get(getOrderNumberListVo.getOrderNo());
                    if(!Objects.isNull(skuNum)){
                        getOrderNumberListVo.setSkuNum(skuNum.toString());
                    }
                }
            }
            return new ResponseResult(data__);
        }else{
            return new ResponseResult(emptyResult);
        }
    }

    @Override
    public ResponseResult<TraceTransReturnGoodsDetailVo> getReturnGoodsDetailByOrderNo(GetRestTemplateByOrderCodeDto getRestTemplateByOrderCodeDto) {
        CustomerInfo infoBean = null;
        try {
            infoBean = UserUtil.getUserData().getCustomerInfo();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return ResponseResult.error("系统异常");
        }
        if(infoBean == null){
            return ResponseResult.error("用户信息有误");
        }
        List<TraceTransReturnGoodsDetailVo> returnGoodsDetailVoList = new ArrayList<>();
        String userCustCode = infoBean.getCustCode();
        LambdaQueryWrapper<TraceTrans> queryWrapper = Wrappers.<TraceTrans>lambdaQuery().orderByDesc(TraceTrans::getTransId);
            queryWrapper.eq(TraceTrans::getSapCustno,userCustCode);
            queryWrapper.eq(TraceTrans::getOrderNo,getRestTemplateByOrderCodeDto.getOrderNo());
            queryWrapper.and(qw ->{
               qw.eq(TraceTrans::getTransType,Constant.TRANSTYPE.RETURN);
               qw.or();
               qw.eq(TraceTrans::getTransType,Constant.TRANSTYPE.RETURN_DRAFT);
            });
        List<TraceTrans> traceTransList = traceTransMapper.selectList(queryWrapper);
        if(!CollectionUtils.isEmpty(traceTransList)){
            String orderSource = getRestTemplateByOrderCodeDto.getOrderNo().length()>=1 ?  getRestTemplateByOrderCodeDto.getOrderNo().substring(0,1) : null ;
            if("T".equalsIgnoreCase(orderSource)){
                orderSource =Constant.RTMORDER_SOURCE.TM;
            }else if("L".equalsIgnoreCase(orderSource) || "A".equalsIgnoreCase(orderSource)){
                orderSource = Constant.ORDERCATEGORY.LONGTAIL;
            }else{
                orderSource = Constant.RTMORDER_SOURCE.GY;
            }
            for (TraceTrans traceTrans : traceTransList) {
                TraceTransReturnGoodsDetailVo returnGoodsDetailVo = TraceTransReturnGoodsDetailVo.builder()
                        .orderNo(traceTrans.getOrderNo())
                        .beadBarcode(traceTrans.getBeadBarcode())
                        .orderTransType(traceTrans.getTransType())
                        .qrCode(traceTrans.getQrCode())
                        .skuCode(traceTrans.getSkuCode())
                        .orderSource(orderSource)
                        .build();

                returnGoodsDetailVoList.add(returnGoodsDetailVo);
            }
        }
        return ResponseResult.seccess(returnGoodsDetailVoList);
    }

    @Override
    public ResponseResult moreSpcdcStatics(GetSpcdcOutStaticDto getSpcdcOutStaticDto) {
        log.info("moreSpcdcStatics params:{}",getSpcdcOutStaticDto);
        UserUtilVo userData = UserUtil.getCurrentUserData();
        User user = userData.getUser();
        List<String> custCodeList = null;
        //参考登陆的权限集合方式getUserDataPermission
        if(user.getType().equals(Constant.USER_TYPE.USER_ADMIN)
                ||user.getType().equals(Constant.USER_TYPE.USER_FINANCE)|| user.getType().equals(Constant.USER_TYPE.USER_PRICING)){
            //管理员 查询所有的服务商信息
        }else if(user.getType().equals(Constant.USER_TYPE.SUER_SP)){
            //获取当前的用户custCode
            String custCode = userData.getCustomerInfo().getCustCode();
            //自己
            getSpcdcOutStaticDto.setSapCustno(custCode);
        }else{
            //其他返回空
            return  new ResponseResult();
        }
        if(StringUtil.isNotEmpty(getSpcdcOutStaticDto.getCustName())){
            getSpcdcOutStaticDto.setCustName("%"+getSpcdcOutStaticDto.getCustName()+"%");
        }
        if(StringUtil.isNotEmpty(getSpcdcOutStaticDto.getOrderNo())){
            getSpcdcOutStaticDto.setOrderNo("%"+getSpcdcOutStaticDto.getOrderNo()+"%");
        }
        if(StringUtil.isNotEmpty(getSpcdcOutStaticDto.getCustomerGpsFactoryName())){
            getSpcdcOutStaticDto.setCustomerGpsFactoryName("%"+getSpcdcOutStaticDto.getCustomerGpsFactoryName()+"%");
        }
        int offset = (getSpcdcOutStaticDto.getPageNum() - 1) * getSpcdcOutStaticDto.getPageSize();
        int size = getSpcdcOutStaticDto.getPageSize();
        IPage<SelectSpcdcoutStaticListVo> page  = new Page<>(getSpcdcOutStaticDto.getPageNum(),getSpcdcOutStaticDto.getPageSize());
        List<SelectSpcdcoutStaticListVo>  resultList=  traceTransMapper.moreSpcdcStaticsData(getSpcdcOutStaticDto,offset,size);
        Integer  count=  traceTransMapper.moreSpcdcStaticsCount(getSpcdcOutStaticDto);
        page.setRecords(resultList);
        page.setTotal(count == null ? 0 : count);
        return ResponseResult.success(page);
    }

    @Override
    public ResponseResult getReturnGoodsByCustCodeNew(GetRestTemplateByCustCodeDto getRestTemplateByCustCodeDto) throws Exception {
        List<GetOrderNumberListVo> emptyResult = new ArrayList<>();
        JSONObject json = new JSONObject();
        List<String> orderList = new ArrayList<>();
        CustomerInfo infoBean = UserUtil.getUserData().getCustomerInfo();
        String userCustCode = infoBean.getCustCode();
        json.put("sapCodeSp", userCustCode);
        json.put("sapCodeRel", getRestTemplateByCustCodeDto.getSapCode());
        //默认查询取消单
        if(StringUtils.isBlank(getRestTemplateByCustCodeDto.getOrderStatus())){
            getRestTemplateByCustCodeDto.setOrderStatus(Constant.RTMORDERSTATUS.RTMORDERTYPETWO);
        }
        json.put("orderStatus", getRestTemplateByCustCodeDto.getOrderStatus());
        log.info("根据用户code获取当前登陆的取消订单信息传入的参数为：{}",JSON.toJSONString(json));
        JSONObject jsonObject = HttpClientUtils.doPost(httpClientUrl + "/api/order/12683/v1/getOrderNumberList", json.toString());
        log.info("根据用户code获取当前登陆的取消订单信息为：{}",JSON.toJSONString(jsonObject));
        if (Objects.isNull(jsonObject.get("data"))) {
            return new ResponseResult();
        }
        JSONArray retData = jsonObject.getJSONArray("data");
        List<GetOrderNumberListVo> data = JSONObject.parseArray(retData.toJSONString(), GetOrderNumberListVo.class);
        if (data.isEmpty()) {
            return new ResponseResult(emptyResult);
        }
        log.info("获取当前用户:{}的数据量订单为：{}",userCustCode,data.size());
        //订单条件过滤
        if(StringUtils.isNotBlank(getRestTemplateByCustCodeDto.getOrderNo())){
            data = data.stream().filter(order -> Objects.equals(order.getOrderNo(),getRestTemplateByCustCodeDto.getOrderNo())).collect(Collectors.toList());
        }
        if (data.isEmpty()) {
            return new ResponseResult(emptyResult);
        }
        //处理订单将订单分为整单和逐条两部分数据
        List<GetOrderNumberListVo> tmOrderList = data;
        if(!CollectionUtils.isEmpty(tmOrderList)){
            //判断订单是否出库,若出库则赋值1不出库则赋值2
            for (GetOrderNumberListVo getOrderNumberListVo : tmOrderList) {
                String orderNo = getOrderNumberListVo.getOrderNo();
                Integer outCount = traceTransMapper.selectCount(Wrappers.<TraceTrans>lambdaQuery().eq(TraceTrans::getOrderNo, orderNo).eq(TraceTrans::getTransType, Constant.TRANSTYPE.OUT));
                if(outCount>0){
                    getOrderNumberListVo.setSpOutboundStatus("1");
                }else{
                    getOrderNumberListVo.setSpOutboundStatus("2");
                }
            }
            log.info("tmOrderList:{}",tmOrderList);
            // 区分整单还是逐条退货
            if("1".equalsIgnoreCase(getRestTemplateByCustCodeDto.getReturnType())){
                // 逐条退单
                //过滤没有扫码出库的
                List<String> notScanorderNoList = tmOrderList.stream().filter(order -> "2".equalsIgnoreCase(order.getSpOutboundStatus())).map(ord -> ord.getOrderNo()).collect(Collectors.toList());
                if(!CollectionUtils.isEmpty(notScanorderNoList)){
                    data = data.stream().filter(order -> !notScanorderNoList.contains(order.getOrderNo())).collect(Collectors.toList());
                }
            }else if("2".equalsIgnoreCase(getRestTemplateByCustCodeDto.getReturnType())){
                // 整体退单
                List<String> scanorderNoList = tmOrderList.stream().filter(order -> "1".equalsIgnoreCase(order.getSpOutboundStatus())).map(ord -> ord.getOrderNo()).collect(Collectors.toList());
                if(!CollectionUtils.isEmpty(scanorderNoList)){
                    data = data.stream().filter(order -> !scanorderNoList.contains(order.getOrderNo())).collect(Collectors.toList());
                }
            }else{
                return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, "退货类型：1：逐条退单；2整体退单(二选一)");
            }
            log.info("data:{}",data);
            if (CollectionUtils.isEmpty(data)) {
                return new ResponseResult(emptyResult);
            }
        }
        List<String> orderNoList = data.stream().map(GetOrderNumberListVo::getOrderNo).collect(Collectors.toList());
        QueryWrapper orderNoRecordQueryWrapper = new QueryWrapper();
        orderNoRecordQueryWrapper.in("order_no", orderNoList);
        if(StringUtils.isNotBlank(getRestTemplateByCustCodeDto.getOrderStatus())){
            orderNoRecordQueryWrapper.in("order_status", Arrays.asList(getRestTemplateByCustCodeDto.getOrderStatus()));
        }
        List<OrderNoRecord> orList = orderNoRecordService.list(orderNoRecordQueryWrapper);
        if (!orList.isEmpty()) {
            orderList = orList.stream().map(OrderNoRecord::getOrderNo).collect(Collectors.toList());
        }
        //已退单数据集合
        List<String> finalOrderList = orderList;
        //退单查询
        if (Constant.ORDERStATUS.ORDERStATUS_TWO.equalsIgnoreCase(getRestTemplateByCustCodeDto.getOrderStatus())) {
            log.info("getReturnGoodsByCustCodeNew+orderNoList : "+orderNoList);
            // 门店数据不存在的集合
            List<String> orderNoL = new ArrayList<>();
            QueryWrapper TraceTransQueryWrapper = new QueryWrapper();
            TraceTransQueryWrapper.in("order_no", orderNoList);
            List<TraceTrans> traceTransList = this.baseMapper.selectList(TraceTransQueryWrapper);
            if (traceTransList.isEmpty()) {
                //判断整单，整单包含订单没出库的订单
                if("2".equalsIgnoreCase(getRestTemplateByCustCodeDto.getReturnType())){
                    if(CollectionUtils.isEmpty(data)){
                        //没有则返回空
                        return  new ResponseResult(emptyResult);
                    }
                }else{
                    //逐条取消没有则返回空
                    return  new ResponseResult(emptyResult);
                }
            }else{
                //非天猫数据
                List<TraceTrans> otherTransList = traceTransList.stream().filter(order -> !Constant.TM_ORDER_NO_PREFIX.equalsIgnoreCase(order.getOrderNo().substring(0, 1))).collect(Collectors.toList());
                //判断整单，整单包含天猫订单没出库的订单
                //判断普通订单（非天猫订单）
                Map<String, List<TraceTrans>> traceTransMap = otherTransList.stream().collect(Collectors.groupingBy(TraceTrans::getOrderNo));
                for (String key : traceTransMap.keySet()) {
                    List<TraceTrans> traceTransLists = traceTransMap.get(key);
                    List<TraceTrans> custTypeList = traceTransLists.stream().filter(item -> Constant.USER_TYPE.SUER_RETAILER.equals(item.getCustType())).collect(Collectors.toList());
                    if (custTypeList.isEmpty()) {
                        orderNoL.add(key);
                    }
                }
                //获取天猫订单，没有出库的记录
                List<GetOrderNumberListVo> tmDataList = data.stream().filter(item -> Constant.RTMORDER_SOURCE.TM.equalsIgnoreCase(item.getOrderSource())).collect(Collectors.toList());
                List<GetOrderNumberListVo> data_other = data.stream().filter(item -> orderNoL.contains(item.getOrderNo())).collect(Collectors.toList());
                log.info("tmDataList:{},data_other:{}",tmDataList,data_other);
                if (data_other.isEmpty()) {
                    if(CollectionUtils.isEmpty(tmDataList)){
                        return new ResponseResult(emptyResult);
                    }else{
                        data = tmDataList;
                    }
                }else{
                    if(CollectionUtils.isEmpty(tmDataList)){
                        data = data_other;
                    }else{
                        data_other.addAll(tmDataList);
                        data = data_other;
                    }
                }
            }
            log.info("过滤后的订单：{}",data);
            //过滤已退单
            List<GetOrderNumberListVo> data__ = data.stream().filter(item -> !finalOrderList.contains(item.getOrderNo())).collect(Collectors.toList());
            if (data__.isEmpty()) {
                return new ResponseResult(emptyResult);
            }
            //查询订单对应半分比
            List<String> oList = data__.stream().map(x -> x.getOrderNo()).collect(Collectors.toList());
            //查询退单的数据,并将已退单的数据放到已扫中(退单的数据包含缓存)
            List<TransVo> allTransVo = this.baseMapper.getOutAndReturnDraftReutrnGoodsTransVo(oList,Constant.ORDERCATEGORY.GY);
            if(!allTransVo.isEmpty()){
                Map<String, Integer> oMap = allTransVo.stream().collect(Collectors.toMap(x -> x.getOrderNo(), x -> x.getSkuNum()));
                for(GetOrderNumberListVo getOrderNumberListVo : data__){
                    Integer skuNum = oMap.get(getOrderNumberListVo.getOrderNo());
                    if(!Objects.isNull(skuNum)){
                        getOrderNumberListVo.setSkuNum(skuNum.toString());
                    }
                }
            }
            return new ResponseResult(data__);
        }else{
            return new ResponseResult(emptyResult);
        }
    }



    @Override
    public void downloadMoreSpcdcData(GetSpcdcOutStaticDto getSpcdcOutStaticDto) {
        log.info("downloadMoreSpcdcData service params:{}",getSpcdcOutStaticDto);
        UserUtilVo userData = UserUtil.getCurrentUserData();
        User user = userData.getUser();
        //参考登陆的权限集合方式getUserDataPermission
        if(user.getType().equals(Constant.USER_TYPE.USER_ADMIN)
                ||user.getType().equals(Constant.USER_TYPE.USER_FINANCE)|| user.getType().equals(Constant.USER_TYPE.USER_PRICING)){
            //管理员 查询所有的服务商信息
        }else if(user.getType().equals(Constant.USER_TYPE.SUER_SP)){
            //获取当前的用户custCode
            String custCode = userData.getCustomerInfo().getCustCode();
            //自己
            getSpcdcOutStaticDto.setSapCustno(custCode);
        }
        if(StringUtil.isNotEmpty(getSpcdcOutStaticDto.getCustName())){
            getSpcdcOutStaticDto.setCustName("%"+getSpcdcOutStaticDto.getCustName()+"%");
        }
        if(StringUtil.isNotEmpty(getSpcdcOutStaticDto.getOrderNo())){
            getSpcdcOutStaticDto.setOrderNo("%"+getSpcdcOutStaticDto.getOrderNo()+"%");
        }
        if(StringUtil.isNotEmpty(getSpcdcOutStaticDto.getCustomerGpsFactoryName())){
            getSpcdcOutStaticDto.setCustomerGpsFactoryName("%"+getSpcdcOutStaticDto.getCustomerGpsFactoryName()+"%");
        }
        List<SelectSpcdcoutStaticListVo>  resultList=  traceTransMapper.moreSpcdcStaticsData(getSpcdcOutStaticDto,null,null);
        Date date = new Date();
        String strDateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String format = sdf.format(date);
        long startTime = System.currentTimeMillis();
        List<MoreSpcdcDataExport> exportList = new ArrayList<>();
        if(!org.springframework.util.CollectionUtils.isEmpty(resultList)){
            exportList = BeanUtil.copyList(resultList, MoreSpcdcDataExport.class);
        }
        String fileName = "多仓出库数据"+"_"+format+".xlsx";
        log.info("=================downloadMoreSpcdcData====== for ==== end Total " + (System.currentTimeMillis() - startTime) + " ms");
        try {
            AlibabaExcelUtils.exportExcel(RequestHolder.getRequest(), RequestHolder.getResponse(), MoreSpcdcDataExport.class, exportList, fileName);
        } catch (IOException e) {
            log.error("downloadMoreSpcdcData export error :{}",e);
        }
        log.info("=================downloadMoreSpcdcData======exportExcel end Total " + (System.currentTimeMillis() - startTime) + " ms");
    }

    @Override
    public boolean traceTransExist(String barcode, String qrCode) {
        LambdaQueryWrapper<TraceTrans> lqw = new LambdaQueryWrapper();
        lqw.eq(TraceTrans::getBeadBarcode, barcode);
        lqw.eq(TraceTrans::getQrCode, qrCode);
        lqw.eq(TraceTrans::getIsDeleted, 0);
        lqw.select(TraceTrans::getTransId);
        List<TraceTrans> result = list(lqw);
        if (result != null && result.size() > 0) {
            return true;
        }
        return false;
    }

    /**
     * 获取六位字母数字随机数
     * @return
     */
    public static String getRandom(){
        String str="ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random=new Random();
        StringBuffer sb=new StringBuffer();
        for(int i=0;i<6;i++){
            int number=random.nextInt(36);
            sb.append(str.charAt(number));
        }
        return sb.toString();
    }

}
