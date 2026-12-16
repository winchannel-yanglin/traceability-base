package com.winchannel.traceability.business.util;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * @author dingyanqing
 * @site
 * @company
 * @create 2022-08-04 14:35
 */
@Component
public class SpringContextUtil implements ApplicationContextAware {
    private static  ApplicationContext context;
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    public static ApplicationContext getContext() {
        return context;
    }

    public static <T> T getBean(Class<T> tClass ){
        return  context.getBean(tClass);
    }
    @SuppressWarnings("unchecked")
    public static <T> T getBean(String beanName ){
        return  (T) context.getBean(beanName);
    }
}
