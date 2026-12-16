package com.winchannel.traceability.commons.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.BeansException;
import org.springframework.util.CollectionUtils;

import java.beans.PropertyDescriptor;
import java.util.*;

/**
 * @author renlf
 * @Description
 * @Date 2022/5/25
 **/
public class BeanUtil extends BeanUtils {
    public BeanUtil() {
    }

    public static void copy(Object source, Object target) {
        copyProperties(source, target);
    }

    public static <S, T> List<T> copyList(List<S> sourceList, Class<T> clazz) throws BeansException {
        if (CollectionUtils.isEmpty(sourceList)) return null;

        List<T> targetList = new ArrayList(sourceList.size());
        Iterator var3 = sourceList.iterator();

        while(var3.hasNext()) {
            S source = (S) var3.next();
            T target = instantiateClass(clazz);
            copyProperties(source, target);
            targetList.add(target);
        }
        return targetList;
    }
    public static <T> Page<T> convertBuildPage(Page<?> sourcePage, Class<T> targetClass) {
        if (Objects.isNull(sourcePage)) {
            return new Page<T>(1,10);
        }
        Page<T> resultPage = new Page<T>(sourcePage.getCurrent(),sourcePage.getSize(),sourcePage.getTotal());
        List<?> records = sourcePage.getRecords();
        if(!CollectionUtils.isEmpty(records)){
            List<T> convert = convert(records, targetClass);
            resultPage.setRecords(convert);
        }
        return resultPage;
    }

    public static <T> IPage<T> convertBuildIPage(IPage<?> sourcePage, Class<T> targetClass) {
        if (Objects.isNull(sourcePage)) {
            return new Page<T>(1,10);
        }
        Page<T> resultPage = new Page<T>(sourcePage.getCurrent(),sourcePage.getSize(),sourcePage.getTotal());
        List<?> records = sourcePage.getRecords();
        if(!CollectionUtils.isEmpty(records)){
            List<T> convert = convert(records, targetClass);
            resultPage.setRecords(convert);
        }
        return resultPage;
    }



    public static <T> T convert(Object source, Class<T> targetClass) {
        return convert(source, targetClass, (String[]) null);
    }

    public static <T> T convert(Object source, T target) {
        return convert(source, target, (String[]) null);
    }

    public static <T> T convertIgnoreNullProperty(Object source, Class<T> targetClass) {
        return convert(source, targetClass, getNullPropertyNames(source));
    }

    public static <T> T convertIgnoreNullProperty(Object source, T target) {
        return convert(source, target, getNullPropertyNames(source));
    }

    public static <T> List<T> convert(List<?> sourceList, Class<T> targetClass) {
        return convert(sourceList, targetClass, false);
    }

    public static <T> List<T> convertIgnoreNullProperty(List<?> sourceList, Class<T> targetClass) {
        return convert(sourceList, targetClass, true);
    }

    private static <T> T convert(Object source, T target, String... ignoreProperties) {
        if (source == null || target == null) {
            return null;
        }
        try {
            BeanUtils.copyProperties(source, target, ignoreProperties);
            return target;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static <T> T convert(Object source, Class<T> targetClass, String... ignoreProperties) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.newInstance();
            BeanUtils.copyProperties(source, target, ignoreProperties);
            return target;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static <T> List<T> convert(List<?> sourceList, Class<T> targetClass, boolean isIgnoreProperties) {
        if (CollectionUtils.isEmpty(sourceList)) {
            return new ArrayList<T>(0);
        }
        List<T> list = new ArrayList<T>(sourceList.size());
        for (Object obj : sourceList) {
            String[] ignoreProperties = (String[]) null;
            if (isIgnoreProperties) {
                ignoreProperties = getNullPropertyNames(obj);
            }
            list.add(convert(obj, targetClass, ignoreProperties));
        }
        return list;
    }

    private static String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        PropertyDescriptor[] pds = src.getPropertyDescriptors();

        Set<String> emptyNames = new HashSet<String>();
        for (PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) {
                emptyNames.add(pd.getName());
            }
        }
        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }


    public static void main(String[] args) {
    }
}
