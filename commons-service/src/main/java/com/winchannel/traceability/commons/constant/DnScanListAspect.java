package com.winchannel.traceability.commons.constant;

import java.lang.annotation.*;

/**
 * @author dingyanqing
 * @site 自定义注解使用该注解则进入到未完成发货单的逻辑
 * @company
 * @create 2023-02-23 14:22
 */
@Target(value = ElementType.METHOD)
@Retention(value = RetentionPolicy.RUNTIME)
@Documented
public @interface DnScanListAspect {
    String value() default "";
}
