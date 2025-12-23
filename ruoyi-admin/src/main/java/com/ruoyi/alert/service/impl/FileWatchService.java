package com.ruoyi.alert.service.impl;

import com.ruoyi.alert.config.SftpProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 文件监控服务
 */
@Service
public class FileWatchService {

    private static final Logger logger = LoggerFactory.getLogger(FileWatchService.class);

    @Autowired
    private SftpProperties sftpProperties;

    @Autowired
    private FileProcessServiceImpl fileProcessService;

    private WatchService watchService;
    private ExecutorService executorService;

    @PostConstruct
    public void init() {
        try {
            startWatching();
        } catch (IOException e) {
            logger.error("Failed to start file watching service", e);
        }
    }

    /**
     * 启动文件监控
     * @throws IOException IO异常
     */
    public void startWatching() throws IOException {
        watchService = FileSystems.getDefault().newWatchService();
        Path dir = Paths.get(sftpProperties.getTmpDir());

        // 注册监听事件：新建文件
        dir.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);

        executorService = Executors.newSingleThreadExecutor();
        executorService.submit(this::watchFiles);

        logger.info("Started watching directory: {}", dir);
    }

    /**
     * 监控文件变化
     */
    private void watchFiles() {
        try {
            while (true) {
                WatchKey key = watchService.take();

                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();

                    if (kind == StandardWatchEventKinds.ENTRY_CREATE) {
                        Path fileName = (Path) event.context();
                        Path fullPath = Paths.get(sftpProperties.getTmpDir()).resolve(fileName);

                        // 只处理JSON文件
                        if (fileName.toString().endsWith(".json")) {
                            logger.info("New JSON file detected: {}", fileName);

                            // 简单延时确保文件完全写入
                            Thread.sleep(1000);

                            // 处理文件
                            fileProcessService.processJsonFile(fullPath);
                        }
                    }
                }

                boolean valid = key.reset();
                if (!valid) {
                    break;
                }
            }
        } catch (InterruptedException e) {
            logger.error("Error watching files", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 停止文件监控
     */
    public void stopWatching() {
        try {
            if (watchService != null) {
                watchService.close();
            }
            if (executorService != null) {
                executorService.shutdown();
            }
        } catch (IOException e) {
            logger.error("Error stopping file watching service", e);
        }
    }
}

