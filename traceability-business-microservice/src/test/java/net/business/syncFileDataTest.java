package net.business;

import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author haohaifeng
 * @version 1.0.0 <br/>
 * @ClassName: syncFileDataTest <br/>
 * @Description: <br/>
 * @createdTime: 2025/9/2 <br/>
 * @updatedTime：
 * @since 1.0.0
 * <p>
 * <p>
 * Copyright (c) 2025, cloud All Rights Reserved.
 */
public class syncFileDataTest {

    @Test
    public void testSync() throws InterruptedException {
        for (int i=0; i<1000; i++) {
            exec(i);
        }
    }

    private static void exec(int i) throws InterruptedException {
        System.out.println("开始执行");
        ExecutorService fixedThreadPool = null;
        try {
            fixedThreadPool = Executors.newFixedThreadPool(1);

            fixedThreadPool.execute(new Runnable() {
                @SneakyThrows
                @Override
                public void run() {
                    Thread.sleep(100);
                    System.out.println("第"+i+"次执行中...");
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            fixedThreadPool.shutdown();
        }
        System.out.println("结束执行");
    }

}
