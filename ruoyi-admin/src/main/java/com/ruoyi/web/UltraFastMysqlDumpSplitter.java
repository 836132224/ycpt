package com.ruoyi.web;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UltraFastMysqlDumpSplitter {
    private static final int THREAD_POOL_SIZE = 32;
    private static final int READ_BUFFER_SIZE = 128 * 1024 * 1024; // 128MB读缓冲区
    private static final int WRITE_BUFFER_SIZE = 64 * 1024 * 1024; // 64MB写缓冲区
    private static final AtomicLong processedBytes = new AtomicLong(0);
    private static final AtomicInteger processedTables = new AtomicInteger(0);
    private static final Logger logger = Logger.getLogger(UltraFastMysqlDumpSplitter.class.getName());

    static {
        // 初始化日志配置...
    }

    public static void main(String[] args) throws Exception {


        String inputFile = "E:\\test.sql";
        String outputDir = "E:\\split_tables\\";

//        String inputFile = "/backupmysql/test/back.sql";
//        String outputDir = "/backupmysql/test/split_tables1";


        // 创建内存映射文件处理线程池
        ExecutorService executor = new ThreadPoolExecutor(
            THREAD_POOL_SIZE, THREAD_POOL_SIZE,
            0L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<>(100),
            new ThreadPoolExecutor.CallerRunsPolicy());

        // 启动监控线程
        startResourceMonitor();
        startProgressMonitor();

        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                new FileInputStream(inputFile),
                StandardCharsets.UTF_8), READ_BUFFER_SIZE)) {

            String currentTable = null;
            BufferedWriter currentWriter = null;
            long tableStartPos = 0;
            String line;

            while ((line = reader.readLine()) != null) {
                processedBytes.addAndGet(line.length() + 1);

                // 检测表开始
                if (line.startsWith("DROP TABLE IF EXISTS")) {
                    if (currentWriter != null) {
                        currentWriter.close();
                        logger.info("Closed table: " + currentTable);
                    }

                    currentTable = extractTableName(line);
                    if (currentTable == null) {
                        currentTable = "table_" + System.nanoTime();
                    }

                    Path outputFile = Paths.get(outputDir, currentTable + ".sql");
                    currentWriter = new BufferedWriter(
                        new OutputStreamWriter(
                            new FileOutputStream(outputFile.toFile(), true),
                            StandardCharsets.UTF_8), WRITE_BUFFER_SIZE);

                    tableStartPos = processedBytes.get();
                    processedTables.incrementAndGet();
                    logger.info(String.format(
                        "Started table %s (Total: %d)",
                        currentTable, processedTables.get()
                    ));
                }

                // 写入当前表文件
                if (currentWriter != null) {
                    currentWriter.write(line);
                    currentWriter.newLine();

                    // 定期flush避免内存占用过高
                    if ((processedBytes.get() - tableStartPos) > WRITE_BUFFER_SIZE) {
                        currentWriter.flush();
                        tableStartPos = processedBytes.get();
                    }
                }
            }

            if (currentWriter != null) {
                currentWriter.close();
            }
        } finally {
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.HOURS);
        }
    }

    private static void startResourceMonitor() {
        new Thread(() -> {
            Runtime runtime = Runtime.getRuntime();
            long startTime = System.currentTimeMillis();

            while (true) {
                try {
                    Thread.sleep(5000);

                    long totalMemory = runtime.totalMemory() / (1024 * 1024);
                    long freeMemory = runtime.freeMemory() / (1024 * 1024);
                    long usedMemory = totalMemory - freeMemory;
                    long elapsed = (System.currentTimeMillis() - startTime) / 1000;

                    logger.info(String.format(
                        "Memory: %dM used / %dM total | Tables: %d | Time: %ds",
                        usedMemory, totalMemory,
                        processedTables.get(), elapsed
                    ));

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Resource monitor error", e);
                }
            }
        }).start();
    }

    private static String extractTableName(String line) {
        String[] patterns = {
            "DROP TABLE IF EXISTS `",
            "DROP TABLE IF EXISTS '",
            "DROP TABLE IF EXISTS \""
        };

        for (String pattern : patterns) {
            int start = line.indexOf(pattern);
            if (start >= 0) {
                start += pattern.length();
                int end = line.indexOf(pattern.charAt(pattern.length()-1), start);
                if (end > start) {
                    return line.substring(start, end);
                }
            }
        }
        return null;
    }

    private static void startProgressMonitor() {
        new Thread(() -> {
            long startTime = System.currentTimeMillis();
            long lastBytes = 0;

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(10000);

                    long currentBytes = processedBytes.get();
                    long elapsed = (System.currentTimeMillis() - startTime) / 1000;
                    double speed = (elapsed > 0) ?
                        (currentBytes - lastBytes) / (10.0 * 1024 * 1024) : 0; // MB/s
                    lastBytes = currentBytes;

                    logger.info(String.format(
                        "Progress: %.2f GB | Speed: %.2f MB/s | Tables: %d | Elapsed: %ds",
                        currentBytes / (1024.0 * 1024 * 1024),
                        speed,
                        processedTables.get(),
                        elapsed
                    ));

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Progress monitor error", e);
                }
            }
        }).start();
    }
}
