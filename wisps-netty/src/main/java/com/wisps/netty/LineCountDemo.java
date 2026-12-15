package com.wisps.netty;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;

public class LineCountDemo {

    Callable<Long> task = new Callable() {
        @Override
        public Long call() throws Exception {
            return null;
        }
    };

    // 每次调用只负责统计一个文件
    private static long countLines(Path file) throws IOException {
        System.out.println("[" + Thread.currentThread().getName() + "] 开始统计：" + file);
        long lines = 0;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            while (reader.readLine() != null) lines++;
        }
        return lines;
    }

    public static void main(String[] args) throws ExecutionException, InterruptedException {
        List<Path> files = Arrays.asList(
                Paths.get("data", "a.txt"),
                Paths.get("data", "b.txt"),
                Paths.get("data", "c.txt")
        );

        System.out.println("数据目录：" + Paths.get("data").toAbsolutePath());

        ThreadPoolExecutor pool = new ThreadPoolExecutor(2, 2, 0L,
                TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(10), new ThreadPoolExecutor.AbortPolicy());

        try {
            List<Future<Long>> futures = new ArrayList<>();
            // A：先提交所有任务
            for (Path file : files) {
                Callable<Long> task = () -> countLines(file);
                futures.add(pool.submit(task));
            }
            // B：再由主线程依次取得结果
            long total = 0;
            int successCount = 0;
            int failureCount = 0;

            for (int i = 0; i < files.size(); i++) {
                Path file = files.get(i);
                try {
                    long lines = futures.get(i).get();
                    total += lines;
                    successCount++;
                    System.out.println(file + "：" + lines + " 行");
                } catch (ExecutionException e) {
                    failureCount++;
                    Throwable cause = e.getCause();
                    System.out.println(file + "：统计失败，原因：" + cause);
                }
                // long lines = futures.get(i).get();
                // System.out.println(files.get(i) + "：" + lines + " 行");
                // total += lines;
            }
            System.out.println("成功文件数：" + successCount);
            System.out.println("失败文件数：" + failureCount);
            System.out.println("成功文件总行数：" + total);
        } finally {
            pool.shutdown();
        }
    }
}