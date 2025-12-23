package com.ruoyi.alert.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * SFTP配置属性
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "sftp")
public class SftpProperties {
    // 临时目录
    private String tmpDir = "D:\\ruoyi\\mysftp\\tmp";
    // 数据目录
    private String dataDir = "D:\\ruoyi\\mysftp\\datas";

    // getters and setters
    public String getTmpDir() {
        return tmpDir;
    }

    public void setTmpDir(String tmpDir) {
        this.tmpDir = tmpDir;
    }

    public String getDataDir() {
        return dataDir;
    }

    public void setDataDir(String dataDir) {
        this.dataDir = dataDir;
    }
}

