package com.ruoyi.alert.service;

import org.springframework.stereotype.Service;

import java.nio.file.Path;

/**
 * 文件处理服务接口
 */
public interface IFileProcessService {

    /**
     * 处理单个JSON文件
     * @param filePath 文件路径
     */
    public void processJsonFile(Path filePath);
}
