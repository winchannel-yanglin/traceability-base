package com.winchannel.traceability.business.service;

import java.util.List;
import java.util.Map;

public interface AsyncService {
    Map<String,String>  getSapSynchronization(List<String> dnCodeList, Map<String, Long> skuMap,String groupingQrCode,String dnCodeType);
    Map<String,String>  getSapSynchronizationNew(List<String> dnCodeList, Map<String, Long> skuMap,String groupingQrCode,String dnCodeType);
}
