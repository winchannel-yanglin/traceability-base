package com.winchannel.traceability.business.service.impl;

import com.winchannel.traceability.business.mapper.UniqueDataCleanupMapper;
import com.winchannel.traceability.business.service.UniqueDataCleanupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 会议约定去重：
 * hash / prod_material / lable_qrcode / lable_pattern / product /
 * qr_code(组合键 qr+bead+gy_do)
 */
@Service
@Slf4j
public class UniqueDataCleanupServiceImpl implements UniqueDataCleanupService {

    public static final String UPDATED_BY = "uniq_cleanup_job";

    @Resource
    private UniqueDataCleanupMapper uniqueDataCleanupMapper;

    @Override
    public Map<String, Object> cleanupAll() {
        Map<String, Object> result = new LinkedHashMap<>();
        long start = System.currentTimeMillis();
        log.info("==####UniqueDataCleanup start~");

        result.put("trace_mdm_qr_code_hash", runOne(
                "trace_mdm_qr_code_hash",
                uniqueDataCleanupMapper::countQrCodeHashDup,
                () -> uniqueDataCleanupMapper.hardDeleteQrCodeHashDup()
        ));
        result.put("trace_prod_material", runOne(
                "trace_prod_material",
                uniqueDataCleanupMapper::countProdMaterialDup,
                () -> uniqueDataCleanupMapper.softDeleteProdMaterialDup(UPDATED_BY)
        ));
        result.put("trace_lable_qrcode", runOne(
                "trace_lable_qrcode",
                uniqueDataCleanupMapper::countLableQrcodeDup,
                () -> uniqueDataCleanupMapper.softDeleteLableQrcodeDup(UPDATED_BY)
        ));
        result.put("trace_lable_pattern", runOne(
                "trace_lable_pattern",
                uniqueDataCleanupMapper::countLablePatternDup,
                () -> uniqueDataCleanupMapper.softDeleteLablePatternDup(UPDATED_BY)
        ));
        result.put("trace_mdm_product", runOne(
                "trace_mdm_product",
                uniqueDataCleanupMapper::countMdmProductDup,
                () -> uniqueDataCleanupMapper.softDeleteMdmProductDup(UPDATED_BY)
        ));
        // 会议键：qr_code + bead_barcode + gy_do_number（Excel 中 bear_code 实为 bead_barcode）
        result.put("trace_mdm_qr_code", runOne(
                "trace_mdm_qr_code",
                uniqueDataCleanupMapper::countMdmQrCodeComboDup,
                () -> uniqueDataCleanupMapper.softDeleteMdmQrCodeComboDup(UPDATED_BY)
        ));
        // 不自动清理：base_customer_info / base_user_role / oevsrp / order_no_sign（业务确认后手工处理）

        result.put("costMs", System.currentTimeMillis() - start);
        log.info("==####UniqueDataCleanup end, result={}", result);
        return result;
    }

    private Map<String, Object> runOne(String table, IntSupplier countFn, IntSupplier cleanFn) {
        Map<String, Object> item = new LinkedHashMap<>();
        try {
            int beforeGroups = countFn.getAsInt();
            item.put("dupGroupsBefore", beforeGroups);
            int affected = 0;
            if (beforeGroups > 0) {
                affected = cleanFn.getAsInt();
            }
            item.put("affectedRows", affected);
            item.put("dupGroupsAfter", countFn.getAsInt());
            item.put("ok", true);
            log.info("==####UniqueDataCleanup table={}, beforeGroups={}, affected={}, afterGroups={}",
                    table, beforeGroups, affected, item.get("dupGroupsAfter"));
        } catch (Exception e) {
            item.put("ok", false);
            item.put("error", e.getMessage());
            log.error("==####UniqueDataCleanup table={} error:{}", table, e.getMessage(), e);
        }
        return item;
    }

    @FunctionalInterface
    private interface IntSupplier {
        int getAsInt();
    }
}
