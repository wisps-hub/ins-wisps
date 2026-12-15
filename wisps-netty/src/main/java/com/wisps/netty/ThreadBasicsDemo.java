package com.wisps.netty;

public class ThreadBasicsDemo {
    public static void main(String[] args) throws InterruptedException {
        log("A：主线程开始");

        Runnable task = () -> {
            log("B：任务开始");

            try {
                // 模拟一段等待时间，这里没有执行真正的 I/O
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            log("C：任务结束");
        };

        Thread worker = new Thread(task, "worker-1");
        worker.start();

        log("D：主线程继续执行");

        worker.join();

        log("E：确认工作线程已结束");
    }

    private static void log(String message) {
        System.out.println(
                "[" + Thread.currentThread().getName() + "] " + message
        );
    }
}
