package com.winchannel.traceability.business.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author dingyanqing
 * @site 请求日志切面获取参数，及返回信息
 * @company
 * @create 2022-07-01 9:57
 */
@Aspect
@Component
@Order(1)
public class AspectConfig {
    private static final Logger log = LoggerFactory.getLogger(AspectConfig.class);
	@Pointcut("execution(* com.winchannel.traceability.*.health.TestController.*(..)) ")
	public void excludeMethod(){}
	@Pointcut("@within(org.springframework.web.bind.annotation.RestController) ||@within(org.springframework.stereotype.Controller)")
	public void includeMethod(){}
    @Around("includeMethod()" +
			"&& !excludeMethod()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable{
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if(requestAttributes== null ){
            return  joinPoint.proceed();
        }
        HttpServletRequest request = requestAttributes.getRequest();

        log.info("----------请求日志的打印start----------");
        List<Object> params = filterArgs(joinPoint.getArgs());
        log.info("请求地址:{}; 请求方式:{} ;请求类方法:{} ;请求类方法参数:{}", Optional.ofNullable(request.getRequestURI()).orElse(null),
                request.getMethod(),joinPoint.getSignature(),params);
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed(joinPoint.getArgs());
        long end = System.currentTimeMillis();
        log.info("----------请求日志的打印end:请求地址:{}，请求类方法参数:{},返回结果为：{}，执行耗时:{} ----------",Optional.ofNullable(request.getRequestURI()).orElse(null),
                params,result, end - start);
        return result;
    }

    private List<Object> filterArgs(Object[] objects) {
        List<Object> result = new ArrayList<>();
        for (Object object : objects) {
            result.add(object);
        }
        return result;
        /*String jsonString  = null;
        if(ArrayUtils.isNotEmpty(objects)){
             jsonString = JSONArray.toJSONString(objects);
        }
        return jsonString;*/
    }
}

