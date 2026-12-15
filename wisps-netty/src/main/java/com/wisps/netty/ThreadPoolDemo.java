package com.wisps.netty;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadPoolDemo {
    public static void main(String[] args) {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                2, 2,
                0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(10),
                new ThreadPoolExecutor.AbortPolicy()
        );

        try {
            for (int i = 1; i <= 5; i++) {
                final int taskId = i;

                pool.execute(() -> {
                    String name = Thread.currentThread().getName();
                    System.out.println(name + " 开始任务 " + taskId);

                    try {
                        // 模拟耗时等待，没有执行真正的 I/O
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }

                    System.out.println(name + " 完成任务 " + taskId);
                });
            }
        } finally {
            pool.shutdown();
        }

        System.out.println("main：提交阶段结束");
    }
}
