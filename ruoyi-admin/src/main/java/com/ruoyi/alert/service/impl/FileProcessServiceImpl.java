package com.ruoyi.alert.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.alert.config.SftpProperties;
import com.ruoyi.alert.domain.UserAlert;
import com.ruoyi.alert.domain.dto.UserAlertDTO;
import com.ruoyi.alert.mapper.UserAlertMapper;
import com.ruoyi.alert.service.IFileProcessService;
import com.ruoyi.alert.utils.AlertDataConverter;
import com.ruoyi.alert.utils.BaseCountryConverterUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 文件处理服务实现类
 */
@Service
public class FileProcessServiceImpl implements IFileProcessService {
    private static final Logger logger = LoggerFactory.getLogger(FileProcessServiceImpl.class);
    @Autowired
    private UserAlertMapper userAlertMapper;
    @Autowired
    private SftpProperties sftpProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();
    // 地市级文件名正则匹配模式
    private static final Pattern FILE_PATTERN_REGION = Pattern.compile(
            "1001_(\\d{4})_(\\d{6})_(\\d{10})_(\\d{14})\\.json");
//            private static final Pattern FILE_PATTERN = Pattern.compile(
//            "1001_([a-zA-Z]+)_([a-zA-Z]+)_(\\d{10})_(\\d{14})\\.json");

    /**
     * 处理单个JSON文件
     * @param filePath 文件路径
     */
    public void processJsonFile(Path filePath) {
        try {
            // 解析文件名获取元数据
            String fileName = filePath.getFileName().toString();
            Matcher matcher = FILE_PATTERN_REGION.matcher(fileName);

            if (!matcher.matches()) {
                logger.warn("Invalid file name format: {}", fileName);
                return;
            }

            String regionAbbr = matcher.group(1);   // 地区缩写
            String countyAbbr = matcher.group(2);   // 区县缩写
            String dataTerm = matcher.group(3);     // 数据周期

            // 读取并解析JSON文件
            List<UserAlertDTO> alertDTOs = readJsonFile(filePath);

            // 转换为实体并保存到数据库
            List<UserAlert> alerts = alertDTOs.stream()
                    .map(AlertDataConverter::convertToEntity)
                    .peek(alert -> {
                        alert.setDeptId(BaseCountryConverterUtils.convertToDeptId(alert.getBaseCoutry()));
                        alert.setSourceFile(fileName);
                    })
                    .collect(Collectors.toList());

            // 批量插入数据库
//            if (!alerts.isEmpty()) {
//                userAlertMapper.batchInsert(alerts);
//                logger.info("Saved {} records from file: {}", alerts.size(), fileName);
//            }

            // 逐条插入数据库以处理重复数据异常
            int successCount = 0;
            int duplicateCount = 0;

            if (!alerts.isEmpty()) {
                for (UserAlert alert : alerts) {
                    try {
                        userAlertMapper.insertUserAlert(alert);
                        successCount++;
                    } catch (DuplicateKeyException e) {
                        logger.debug("Duplicate record ignored: MSISDN={}, CITY={}, TYPE={}, HOST={}",
                                alert.getMsisdn(), alert.getCity(), alert.getType(), alert.getHost());
                        duplicateCount++;
                    } catch (Exception e) {
                        logger.warn("Failed to insert alert record: MSISDN={}, CITY={}, TYPE={}, HOST={}",
                                alert.getMsisdn(), alert.getCity(), alert.getType(), alert.getHost(), e);
                    }
                }

                logger.info("Processing file {}: total={}, success={}, duplicates={}",
                        fileName, alerts.size(), successCount, duplicateCount);
            }

            // 移动文件到目标目录
            moveFileToTargetDirectory(filePath, regionAbbr, countyAbbr, dataTerm);

        } catch (Exception e) {
            logger.error("Error processing file: " + filePath, e);
        }
    }

    /**
     * 读取并解析JSON文件
     * @param filePath 文件路径
     * @return UserAlertDTO列表
     * @throws IOException IO异常
     */
    private List<UserAlertDTO> readJsonFile(Path filePath) throws IOException {
        List<UserAlertDTO> result = new java.util.ArrayList<>();
        // 按行读取文件
        List<String> lines = Files.readAllLines(filePath);
        for (String line : lines) {
            // 跳过空行
            if (line.trim().isEmpty()) {
                continue;
            }

            // 解析每一行的JSON对象
            UserAlertDTO dto = objectMapper.readValue(line, UserAlertDTO.class);
            result.add(dto);
        }
        return result;
    }

    /**
     * 将文件移动到目标目录
     * @param sourcePath 源文件路径
     * @param regionAbbr 地区缩写
     * @param countyAbbr 区县缩写
     * @param dataTerm 数据周期
     * @throws IOException IO异常
     */
    private void moveFileToTargetDirectory(Path sourcePath, String regionAbbr, String countyAbbr, String dataTerm)
            throws IOException {
        // 构建目标目录路径
        String targetDirPath = sftpProperties.getDataDir() + "/" + regionAbbr + "-" + countyAbbr + "/" +
                dataTerm.substring(0, 8); // 取年月日作为子目录

        Path targetDir = Paths.get(targetDirPath);
        // 创建目标目录（如果不存在）
        Files.createDirectories(targetDir);

        // 构建目标文件路径
        Path targetPath = targetDir.resolve(sourcePath.getFileName());

        // 移动文件
        Files.move(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);

        logger.info("Moved file to: {}", targetPath);
    }
}
