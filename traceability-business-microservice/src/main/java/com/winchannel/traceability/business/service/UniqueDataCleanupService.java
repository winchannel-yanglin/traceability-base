package com.winchannel.traceability.business.service;

import java.util.Map;

/**
 * 唯一键相关重复数据清理（会议备注：任务删除重复数据+索引优化）
 */
public interface UniqueDataCleanupService {

    /**
     * 执行全部约定表去重，返回各表清理前重复组数与影响行数。
     */
    Map<String, Object> cleanupAll();
}
