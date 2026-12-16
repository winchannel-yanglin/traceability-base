package com.winchannel.traceability.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.winchannel.traceability.business.conf.GoodYearConfigConstants;
import com.winchannel.traceability.business.mapper.SpeGyTraceSyncQrcodeVerMapper;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncQrcodeVer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class TraceabilityQrcodeVerDataReader extends DefaultHandler implements GoodYearConfigConstants {
    String className = "com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncQrcodeVer";
    Object bean = null;
    String value = null;
    String curProperty = null;
    Date createTime ;
    Map<String,String> parentNode = new HashMap<>();
    @Resource
    private SpeGyTraceSyncQrcodeVerMapper speGyTraceSyncQrcodeVerMapper;

    public static TraceabilityQrcodeVerDataReader traceabilityQrcodeVerDataReader;

    @PostConstruct
    public void init() {
        traceabilityQrcodeVerDataReader = this;
        traceabilityQrcodeVerDataReader.speGyTraceSyncQrcodeVerMapper = this.speGyTraceSyncQrcodeVerMapper;
    }


    TraceabilityQrcodeVerDataReader(){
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
        log.info("------###### Taceability Qrcode_ver-发票解析开始");
    }


    /**
     * 用来标识解析结束
     */
    @Override
    public void endDocument() throws SAXException {
        // TODO Auto-generated method stub
        super.endDocument();
        log.info("------###### Taceability Qrcode_ver-解析结束");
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
            try {
                Date currTime = new Date();
                SpeGyTraceSyncQrcodeVer speGyTraceSyncQrcodeVer = new SpeGyTraceSyncQrcodeVer();
                PropertyUtils.setProperty(bean,"created",createTime);
                PropertyUtils.setProperty(bean,"updated",currTime);
                BeanUtils.copyProperties(bean,speGyTraceSyncQrcodeVer);
                QueryWrapper<SpeGyTraceSyncQrcodeVer> qw = new QueryWrapper<>();
                qw.eq("gycode",speGyTraceSyncQrcodeVer.getGycode());
                List<SpeGyTraceSyncQrcodeVer> speGyTraceSyncQrcodeVerList = traceabilityQrcodeVerDataReader.speGyTraceSyncQrcodeVerMapper.selectList(qw);
                if (speGyTraceSyncQrcodeVerList == null || speGyTraceSyncQrcodeVerList.size() == 0) {
                    traceabilityQrcodeVerDataReader.speGyTraceSyncQrcodeVerMapper.save(speGyTraceSyncQrcodeVer);
                }
//                session.save(bean);
            }catch (Exception e) {
                log.info("------ ### endElement save bean: " + e.getMessage());
                e.printStackTrace();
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
