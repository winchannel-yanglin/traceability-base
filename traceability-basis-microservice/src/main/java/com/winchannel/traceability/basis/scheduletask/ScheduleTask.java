package com.winchannel.traceability.basis.scheduletask;

import com.winchannel.traceability.basis.service.UserService;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/6/1610:00
 */

@Component
@Slf4j
public class ScheduleTask {

    @Autowired
    UserService userService;

    /**
     * name属性：锁名称，必须指定，每次只能执行一个具有相同名字的任务，锁名称应该是全局唯一的;
     *lockAtMostFor属性：设置锁的最大持有时间,为了解决如果持有锁的节点挂了,无法释放锁,其他节点无法进行下一次任务;
     *lockAtMostForString属性：成功执行任务的节点所能拥有的独占锁的最长时间的字符串表达，例如“PT1M”表示为1分钟
     *lockAtLeastFor属性：指定保留锁的最短时间。主要目的是在任务非常短的且节点之间存在时钟差异的情况下防止多个节点执行。这个属性是锁的持有时间。
     */


    /**
    * @Description: 同步b2b用户
    * @throws
    * @author liuhaowen
    * @date 2021/7/26 17:54
    */
    //@Scheduled(cron = "0 00 03 ? * *")
    @SchedulerLock(name = "synchronizationUserTiming", lockAtMostFor = "10M", lockAtLeastFor = "10M")
    public void synchronizationUserTiming(){
        try {
            log.info("B2bController-synchronizationUserTiming: 开始");
            userService.synchronizationUserTiming();
        } catch (Exception e) {
            log.error("saveProdectData 异常"+e);
            e.printStackTrace();
        }
    }

}
