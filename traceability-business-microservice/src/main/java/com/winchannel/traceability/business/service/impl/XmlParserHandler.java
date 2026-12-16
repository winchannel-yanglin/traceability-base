package com.winchannel.traceability.business.service.impl;



import org.springframework.stereotype.Component;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.util.HashMap;
import java.util.Map;

@Component
public class XmlParserHandler {

    public Map<String,String> parserdata(String entityType, String dataFileName, String fileName) {
        Map<String,String> resultMap = new HashMap<String,String>();
        SAXParserFactory factory = SAXParserFactory.newInstance();
        try {
            SAXParser parser = factory.newSAXParser();
            if(entityType.equalsIgnoreCase("traceMaster")) {
                TraceabilityMasterDataReader dataReader = new TraceabilityMasterDataReader();

//                TraceabilityMasterDataReader instance = TraceabilityMasterDataReader.getInstance();
                parser.parse(dataFileName, dataReader);
                resultMap.put("state","true");
                resultMap.put("msg","success");
            } else if(entityType.equalsIgnoreCase("qrCodeVer")) {
                TraceabilityQrcodeVerDataReader dataReader = new TraceabilityQrcodeVerDataReader();
                parser.parse(dataFileName, dataReader);
                resultMap.put("state","true");
                resultMap.put("msg","success");
            } else if(entityType.equalsIgnoreCase("qrCodeRec")) {
                TraceabilityQrcodeRecDataReader dataReader = new TraceabilityQrcodeRecDataReader();
                dataReader.setFileName(fileName);
                parser.parse(dataFileName, dataReader);
                resultMap.put("state","true");
                resultMap.put("msg","success");
            } else {
                resultMap.put("state","false");
                resultMap.put("msg","parameter entityType is not correct.");
            }

        }catch (Exception e) {
            // TODO Auto-generated catch block
            resultMap.put("state","false");
            resultMap.put("msg",e.getMessage());
            e.printStackTrace();
        }
        return resultMap;
    }
}
