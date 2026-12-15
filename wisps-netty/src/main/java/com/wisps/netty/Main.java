package com.wisps.netty;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.Callable;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("当前线程 " + Thread.currentThread().getName());
        // 执行过程如下
        // 执行 main() 的线程打印 “开始读取”。
        System.out.println("开始读取");
        // 它调用读取文件的方法。
        byte[] bytes = Files.readAllBytes(Paths.get("device.txt"));
        // 等读取成功并返回后，它继续转换、打印内容。
        String text = new String(bytes, StandardCharsets.UTF_8);
        System.out.println(text);
        // 最后打印“处理结束”。
        System.out.println("处理结束");
        task.run(); // 当前线程直接执行任务
        new Thread(task, "sub-thread").start(); // 启动新线程，由它执行任务
    }

    // 一项没有返回值的任务
    // (只创建了一个描述任务的对象，任务还没有运行，也没有新线程被启动)
    static Runnable task = () -> {
        System.out.println(
                "执行任务的线程：" + Thread.currentThread().getName()
        );
    };

    // 一项有返回值的任务
    Callable<Boolean> cTask = () -> {
        System.out.println(
                "执行任务的线程：" + Thread.currentThread().getName()
        );
        return true;
    };
}