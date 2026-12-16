package com.winchannel.traceability.business.util;

import com.winchannel.traceability.commons.constant.Constant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 基于redis的原子命令incr实现唯一code生成
 * @date 2021/4/2617:21
 */
@Component
@Slf4j
public class UniqueCode {


    private static StringRedisTemplate stringRedisTemplate;
    @Autowired
    public void setRedisTemplate(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
    * @Description: 根据传入key生成唯一code
    * @throws
    * @author liuhaowen
    * @date 2021/4/26 19:53
    */
    public static String retIncrCode(String key){
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd");
        String format = df.format(new Date());
        Long increment = stringRedisTemplate.opsForValue().increment(Constant.UNIQUE+key);
        Integer remainSecondsOneDay = getRemainSecondsOneDay(new Date());
        // 设置key的有效期是当前时间剩余秒数
        stringRedisTemplate.expire(Constant.UNIQUE+key,remainSecondsOneDay, TimeUnit.SECONDS);
        // 返回传入key+日期+incr计数器补零code
        String s = key+format+String.format("%04d", increment);
        log.info(s);
        return s;
    }

    /**
    * @Description: 计算当前时间距离一天结束的秒数
    * @throws
    * @author liuhaowen
    * @date 2021/4/26 19:47
    */
    public static Integer getRemainSecondsOneDay(Date currentDate) {
        LocalDateTime midnight = LocalDateTime.ofInstant(currentDate.toInstant(),
                ZoneId.systemDefault()).plusDays(1).withHour(0).withMinute(0)
                .withSecond(0).withNano(0);
        LocalDateTime currentDateTime = LocalDateTime.ofInstant(currentDate.toInstant(),
                ZoneId.systemDefault());
        long seconds = ChronoUnit.SECONDS.between(currentDateTime, midnight);
        return (int) seconds;
    }

}
