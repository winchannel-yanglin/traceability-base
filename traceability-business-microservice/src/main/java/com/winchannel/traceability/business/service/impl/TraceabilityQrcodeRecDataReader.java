package com.winchannel.traceability.business.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.winchannel.traceability.business.conf.GoodYearConfigConstants;
import com.winchannel.traceability.business.enums.TpMasterDataSyncTypeEnum;
import com.winchannel.traceability.business.mapper.SpeGyTraceSftpAnalysisLogDetailMapper;
import com.winchannel.traceability.business.mapper.SpeGyTraceSftpAnalysisLogMapper;
import com.winchannel.traceability.business.mapper.SpeGyTraceSyncQrcodeRecMapper;
import com.winchannel.traceability.business.util.JsonUtil;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSftpAnalysisLog;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSftpAnalysisLogDetail;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncQrcodeRec;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;

@Slf4j
@Service
public class TraceabilityQrcodeRecDataReader extends DefaultHandler implements GoodYearConfigConstants  {
    String className = "com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncQrcodeRec";
    Object bean = null;
    String value = null;
    String curProperty = null;
    Date createTime ;
    Map<String,String> parentNode = new HashMap<>();

    //解析总条数
    private int analysisTotalCount = 0;
    //解析失败条数
    private int failAnalysisCount = 0;
    //解析成功条数
    private int successAnalysisCount = 0;

    SpeGyTraceSftpAnalysisLog sftpAnalysisLog = new SpeGyTraceSftpAnalysisLog();
    List<SpeGyTraceSftpAnalysisLogDetail> sftpAnalysisLogDetailList = new ArrayList<>();

    /**
     * 文件名
     */
    String fileName;

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Resource
    private SpeGyTraceSyncQrcodeRecMapper speGyTraceSyncQrcodeRecMapper;
    @Autowired
    private SpeGyTraceSftpAnalysisLogMapper sftpAnalysisLogMapper;
    @Autowired
    private SpeGyTraceSftpAnalysisLogDetailMapper sftpAnalysisLogDetailMapper;

    public static TraceabilityQrcodeRecDataReader traceabilityQrcodeRecDataReader;

    @PostConstruct
    public void init() {
        traceabilityQrcodeRecDataReader = this;
        traceabilityQrcodeRecDataReader.speGyTraceSyncQrcodeRecMapper = this.speGyTraceSyncQrcodeRecMapper;
        traceabilityQrcodeRecDataReader.sftpAnalysisLogMapper = this.sftpAnalysisLogMapper;
        traceabilityQrcodeRecDataReader.sftpAnalysisLogDetailMapper = this.sftpAnalysisLogDetailMapper;
    }

    TraceabilityQrcodeRecDataReader(){
        initParentInfo();
        createTime = new Date();
    }

    private void initParentInfo() {
        parentNode.clear();
    }

    /**
     * 用来标识解析开始
     */
    @Override
    public void startDocument() throws SAXException {
        // TODO Auto-generated method stub
        super.startDocument();
        log.info("------###### Taceability Qrcode_Rec-解析开始，fileName："+fileName);

        //保存解析日志记录
        if(StringUtils.isNotBlank(fileName)){
            sftpAnalysisLog.setId(JsonUtil.getUUID());
            sftpAnalysisLog.setFileName(fileName);
            sftpAnalysisLog.setAnalysisFileType(TpMasterDataSyncTypeEnum.SYNC_SFTP_QR_CODE_REC.getText());
            sftpAnalysisLog.setCreatedTime(new Date());
            sftpAnalysisLog.setUpdatedTime(new Date());
            traceabilityQrcodeRecDataReader.sftpAnalysisLogMapper.insertOne(sftpAnalysisLog);
        }

    }


    /**
     * 用来标识解析结束
     */
    @Override
    public void endDocument() throws SAXException {
        // TODO Auto-generated method stub
        super.endDocument();
        log.info("------###### Taceability Qrcode_Rec解析结束，fileName："+fileName+"，analysisTotalCount："+analysisTotalCount);

        if(StringUtils.isNotBlank(fileName)){
            //更新SFTP解析日志
            sftpAnalysisLog.setUpdatedTime(new Date());
            sftpAnalysisLog.setTotalAnalysisCount(analysisTotalCount);
            sftpAnalysisLog.setFailAnalysisCount(failAnalysisCount);
            sftpAnalysisLog.setSuccessAnalysisCount(successAnalysisCount);
            traceabilityQrcodeRecDataReader.sftpAnalysisLogMapper.updateSftpAnalysisLogById(sftpAnalysisLog);

            //解析失败明细保存
            if(!CollectionUtils.isEmpty(sftpAnalysisLogDetailList)){
                traceabilityQrcodeRecDataReader.sftpAnalysisLogDetailMapper.insertBatch(sftpAnalysisLogDetailList);
            }
        }

    }


    @Override
    public void startElement(String uri, String localName, String qName,
                             Attributes attributes) throws SAXException {
        //调用DefaultHandler类的startElement方法
        super.startElement(uri, localName, qName, attributes);
        curProperty = qName.toLowerCase();
        //log.info("------###### startElement qName :" + qName + " | localName:" + localName + " | uri:" +uri);
        if(qName.contains(ROW)) {
            try {
                bean = Class.forName(className).newInstance();
            }catch (Exception e) {
                log.info("------ ### startElement error qName:" + qName + " , mes:" +e.getMessage());
                e.printStackTrace();
            }
        } else if (RECORD.equalsIgnoreCase(qName)) {
            initParentInfo();
        }

    }

    @Override
    public void endElement(String uri, String localName, String qName)
            throws SAXException {
        //调用DefaultHandler类的endElement方法
        super.endElement(uri, localName, qName);
        //log.info("------###### endElement qName :" + qName + " | localName:" + localName + " | uri:" +uri);
        if(qName.contains(ROW)) {
            SpeGyTraceSyncQrcodeRec speGyTraceSyncQrcodeRec = new SpeGyTraceSyncQrcodeRec();
            try {
                Date currTime = new Date();
                PropertyUtils.setProperty(bean,"created",createTime);
                PropertyUtils.setProperty(bean,"updated",currTime);
                BeanUtils.copyProperties(bean,speGyTraceSyncQrcodeRec);
//                QueryWrapper<SpeGyTraceSyncQrcodeRec> qw = new QueryWrapper<>();
//                qw.eq("QRCODE",speGyTraceSyncQrcodeRec.getQrcode());
//                List<SpeGyTraceSyncQrcodeRec> speGyTraceSyncQrcodeRecs = traceabilityQrcodeRecDataReader.speGyTraceSyncQrcodeRecMapper.selectList(qw);
                analysisTotalCount ++;
                List<SpeGyTraceSyncQrcodeRec> speGyTraceSyncQrcodeRecs = traceabilityQrcodeRecDataReader.speGyTraceSyncQrcodeRecMapper.getByQrcode(speGyTraceSyncQrcodeRec.getQrcode());
                if (speGyTraceSyncQrcodeRecs == null || speGyTraceSyncQrcodeRecs.size() == 0) {
                    traceabilityQrcodeRecDataReader.speGyTraceSyncQrcodeRecMapper.save(speGyTraceSyncQrcodeRec);
                    successAnalysisCount++;
                }
//                session.save(bean);
            }catch (Exception e) {
                log.info("------ ### endElement save bean: " + e.getMessage());

                if(StringUtils.isNotBlank(fileName)){
                    //解析失败条数累加
                    failAnalysisCount++;
                    sftpAnalysisLog.setIsExistErrorData("1");
                    //汇总解析失败明细
                    SpeGyTraceSftpAnalysisLogDetail sftpAnalysisLogDetail = new SpeGyTraceSftpAnalysisLogDetail();
                    sftpAnalysisLogDetail.setSftpAnalysisId(sftpAnalysisLog.getId());
                    sftpAnalysisLogDetail.setRowNum(failAnalysisCount);
                    sftpAnalysisLogDetail.setCreatedTime(new Date());
                    sftpAnalysisLogDetail.setAnalysisRecordInfo(JsonUtil.toJSONString(speGyTraceSyncQrcodeRec));
                    sftpAnalysisLogDetailList.add(sftpAnalysisLogDetail);
                }

//                e.printStackTrace();
            }

        }
    }

    @Override
    public void characters(char[] ch, int start, int length) throws SAXException{
        super.characters(ch, start, length);
        value = new String(ch, start, length);
        if (StringUtils.isNotBlank(value)) {
            // log.info("------###### 节点值是：" + value);
            //暂存上级节点
            if(parentNode.containsKey(curProperty)){
                parentNode.put(curProperty,parentNode.get(curProperty) + value);
            }else {
                try {
                    if (StringUtils.isNotBlank((String)PropertyUtils.getProperty(bean,curProperty))) {
                        PropertyUtils.setProperty(bean,curProperty, PropertyUtils.getProperty(bean,curProperty) + value);
                    } else {
                        PropertyUtils.setProperty(bean,curProperty, value);
                    }
                }catch (Exception e) {
                    log.info("------ ### curProperty: " + curProperty + " | characters error: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }


}
