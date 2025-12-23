package com.ruoyi.alert.service.impl;

import com.ruoyi.alert.domain.AlertQueryDO;
import com.ruoyi.alert.domain.AlertTask;
import com.ruoyi.alert.domain.DetailInfoVO;
import com.ruoyi.alert.domain.UserAlert;
import com.ruoyi.alert.mapper.AlertTaskMapper;
import com.ruoyi.alert.mapper.UserAlertMapper;
import com.ruoyi.alert.service.IAlertTaskService;
import com.ruoyi.alert.service.IUserAlertService;
import com.ruoyi.alert.utils.BaseCountryConverterUtils;
import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.bean.BeanValidators;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Validator;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;



/**
 * 用户预警信息Service业务层处理
 *
 * @author why
 * @date 2025-08-28
 */
@Service
@RequiredArgsConstructor
public class UserAlertServiceImpl implements IUserAlertService
{
    private static final Logger log = LoggerFactory.getLogger(UserAlertServiceImpl.class);
    private static final String BR = "<br/>";
    private static final String CANNOTMEETPATTERN = "/cannotMeet/";
    private final IAlertTaskService alertTaskService;
    private final UserAlertMapper userAlertMapper;
    private final AlertTaskMapper alertTaskMapper;
    protected final Validator validator;

    @Value("${ruoyi.profile}")
    private String uploadPath;

    /**
     * 查询用户预警信息
     *
     * @param id 用户预警信息主键
     * @return 用户预警信息
     */
    @Override
    public UserAlert selectUserAlertById(Long id)
    {
        return userAlertMapper.selectUserAlertById(id);
    }

    /**
     * 查询用户预警信息列表
     *
     * @param userAlert 用户预警信息
     * @return 用户预警信息
     */
    @Override
    @DataScope(deptAlias = "d")
    public List<UserAlert> selectUserAlertList(UserAlert userAlert)
    {
        return userAlertMapper.selectUserAlertList(userAlert);
    }

    /**
     * 查询用户预警与处置信息列表
     * @param userAlert
     * @return
     */
    @Override
    @DataScope(deptAlias = "d")
    public List<AlertQueryDO> selectUserAndAlertList(UserAlert userAlert) {
        return userAlertMapper.selectUserAndAlertList(userAlert);
    }

    /**
     * 查询用户预警与处置信息列表（非人工处置）
     * @param userAlert
     * @return
     */
    @Override
    public List<AlertQueryDO> selectNonManualUserAndAlertList(UserAlert userAlert) {
        return userAlertMapper.selectNonManualUserAndAlertList(userAlert);
    }

    /**
     * 查询用户预警与处置详细信息
     * @param userAlert
     * @return
     */
//    @Override
//    public DetailInfoVO selectDetailInfoById(Long id) {
//        return userAlertMapper.selectDetailInfoById(id);
//    }
    @Override
    @DataScope(deptAlias = "d")
    public DetailInfoVO selectDetailInfoById(UserAlert userAlert) {
        List<DetailInfoVO> list = userAlertMapper.selectDetailInfoList(userAlert);
        if (list == null || list.isEmpty()) {
            throw new ServiceException("用户无访问权限");
        }
        return list.get(0);
    }

    /**
     * 查询所有用户预警与处置详细信息列表
     * @param userAlert 用户预警信息查询条件
     * @return
     */
    @Override
    @DataScope(deptAlias = "d")
    public List<DetailInfoVO> selectDetailInfoList(UserAlert userAlert) {
        List<DetailInfoVO> list = userAlertMapper.selectDetailInfoList(userAlert);
        return list.isEmpty() ? null : list;
    }

    /**
     *  工具方法：判断集合是否为空
     */
    private boolean isEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }

    /**
     * 导入数据
     * @param detailInfoList 用户预警信息列表
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importUserAlert(List<DetailInfoVO> detailInfoList, boolean updateSupport, String operName) {
        if (isEmpty(detailInfoList)) {
            throw new ServiceException("导入用户数据不能为空！");
        }

        AtomicInteger successNum = new AtomicInteger();
        AtomicInteger failureNum = new AtomicInteger();
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();

        for (DetailInfoVO detailInfo : detailInfoList) {
            // 单条数据处理：使用单独方法封装，降低循环内复杂度
            processDetail(detailInfo, updateSupport, successMsg, failureMsg,
                    successNum::getAndIncrement, failureNum::getAndIncrement);
        }

        // 结果处理：单一出口
        return buildResult(successNum, failureNum, successMsg, failureMsg);
    }

    /**
     * 处理单条数据（完全消除循环内的条件嵌套）
     */
    private void processDetail(DetailInfoVO detailInfo, boolean updateSupport,
                               StringBuilder successMsg, StringBuilder failureMsg,
                               Runnable onSuccess, Runnable onFailure) {
        try {
            BeanValidators.validateWithException(validator, detailInfo);
            DetailInfoVO existing = userAlertMapper.selectDetailInfoById(detailInfo.getId());

            // 分支1：不存在则新增
            if (Objects.isNull(existing)) {
                saveNewRecord(detailInfo);
                onSuccess.run();
                successMsg.append(BR).append(successMsg.length() + 1).append("、序号：").append(detailInfo.getId()).append(" 导入成功");
                return; // 提前返回，减少else
            }

            // 分支2：存在且允许更新则更新
            if (updateSupport) {
                updateExistingRecord(detailInfo);
                onSuccess.run();
                successMsg.append(BR).append(successMsg.length() + 1).append("、序号：").append(detailInfo.getId()).append(" 更新成功");
                return; // 提前返回，减少else
            }

            // 分支3：存在且不允许更新则记录失败
            onFailure.run();
            failureMsg.append(BR).append(failureMsg.length() + 1).append("、序号：").append(detailInfo.getId()).append(" 已存在");

        } catch (Exception e) {
            // 异常处理分支
            onFailure.run();
            String errorMsg = BR + failureMsg.length() + 1 + "、序号：" + detailInfo.getId() + " 导入失败：";
            failureMsg.append(errorMsg).append(e.getMessage());
            log.error(errorMsg, e);
        }
    }

    /**
     * 保存新记录（纯新增逻辑，无分支）
     */
    private void saveNewRecord(DetailInfoVO detailInfo) {
        UserAlert userAlert = convertToUserAlert(detailInfo);
        UserAlert existingUserAlert = userAlertMapper.selectUserAlertById(detailInfo.getId());
        userAlert.setDataTerm(existingUserAlert != null ? existingUserAlert.getDataTerm() : null);
        userAlert.setDeptId(BaseCountryConverterUtils.convertToDeptId(detailInfo.getBaseCoutry()));
        this.insertUserAlert(userAlert);

        AlertTask alertTask = convertToAlertTask(detailInfo);
        if (hasAlertTaskData(alertTask)) {
            alertTaskMapper.insertAlertTask(alertTask);
        }
    }

    /**
     * 更新已有记录（纯更新逻辑，无分支）
     */
    private void updateExistingRecord(DetailInfoVO detailInfo) {
        UserAlert userAlert = convertToUserAlert(detailInfo);
        userAlertMapper.updateUserAlert(userAlert);

        AlertTask alertTask = convertToAlertTask(detailInfo);
        boolean taskExists = alertTaskMapper.selectAlertTaskById(detailInfo.getId()) != null;

        if (taskExists) {
            alertTaskMapper.updateAlertTask(alertTask);
        } else if (hasAlertTaskData(alertTask)) {
            alertTaskMapper.insertAlertTask(alertTask);
        }
    }

    /**
     * 构建最终结果（单一出口）
     */
    private String buildResult(AtomicInteger successNum, AtomicInteger failureNum,
                               StringBuilder successMsg, StringBuilder failureMsg) {

        int failureCount = failureNum.get();
        int successCount = successNum.get();

        if (failureCount > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureCount + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        }

        successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successCount + " 条，数据如下：");
        return successMsg.toString();
    }


    /**
     * 转换为UserAlert对象
     */
    private UserAlert convertToUserAlert(DetailInfoVO detailInfo) {
        UserAlert userAlert = new UserAlert();
        userAlert.setId(detailInfo.getId());
        userAlert.setMsisdn(detailInfo.getMsisdn());
        userAlert.setCity(detailInfo.getCity());
        userAlert.setType(detailInfo.getType());
        userAlert.setHost(detailInfo.getHost());
        userAlert.setCnName(detailInfo.getCnName());
        userAlert.setSubcat(detailInfo.getSubcat());
        userAlert.setProtocol(detailInfo.getProtocol());
        userAlert.setCnt(detailInfo.getCnt());
        userAlert.setStartTime(detailInfo.getStartTime());
        userAlert.setEndTime(detailInfo.getEndTime());
        userAlert.setBaseCity(detailInfo.getBaseCity());
        userAlert.setBaseCoutry(detailInfo.getBaseCoutry());
        userAlert.setBaseAdcode(detailInfo.getBaseAdcode());
        userAlert.setBaseTown(detailInfo.getBaseTown());
        userAlert.setBaseTowncode(detailInfo.getBaseTowncode());
        return userAlert;
    }

    /**
     * 转换为AlertTask对象
     */
    private AlertTask convertToAlertTask(DetailInfoVO detailInfo) {
        AlertTask alertTask = new AlertTask();
        alertTask.setId(detailInfo.getId());
        alertTask.setMsisdn(detailInfo.getMsisdn());
        alertTask.setDisposalMethod(detailInfo.getDisposalMethod());
        alertTask.setFeedbackStatus(detailInfo.getFeedbackStatus());
        alertTask.setPhoneContactResult(detailInfo.getPhoneContactResult());
        alertTask.setNoPhoneContactReason(detailInfo.getNoPhoneContactReason());
        alertTask.setFeedbackResult(detailInfo.getFeedbackResult());
        alertTask.setInterceptAmount(detailInfo.getInterceptAmount());
        alertTask.setMeetResult(detailInfo.getMeetResult());
        alertTask.setMeetDutyUnit(detailInfo.getMeetDutyUnit());
        alertTask.setMeetDutyOfficer(detailInfo.getMeetDutyOfficer());
        alertTask.setMeetAddress(detailInfo.getMeetAddress());
        alertTask.setNoMeetReason(detailInfo.getNoMeetReason());
        alertTask.setCannotMeetFilePath(detailInfo.getCannotMeetFilePath());
        alertTask.setCheatedType(detailInfo.getCheatedType());
        alertTask.setIsReport(detailInfo.getIsReport());
        alertTask.setCheatedAmount(detailInfo.getCheatedAmount());
        alertTask.setRemark(detailInfo.getRemark());
        return alertTask;
    }

    /**
     * 新增用户预警信息
     *
     * @param userAlert 用户预警信息
     * @return 结果
     */
    @Override
    public int insertUserAlert(UserAlert userAlert)
    {
        return userAlertMapper.insertUserAlert(userAlert);
    }

    /**
     * 处理文件下载的方法
     */
    @Override
    public void processFileDownload(Long id, String fileName, HttpServletResponse response) throws IOException {
        try {
            // 1. 验证uploadPath合法性
            if (StringUtils.isEmpty(uploadPath)) {
                throw new IllegalArgumentException("上传目录配置为空");
            }
            File uploadDir = new File(uploadPath);
            if (!uploadDir.isAbsolute()) {
                throw new IllegalArgumentException("上传目录必须配置为绝对路径: " + uploadPath);
            }
            // 获取uploadPath的规范化路径（消除相对路径、符号链接等）
            String uploadDirCanonicalPath = uploadDir.getCanonicalPath();

            // 2. 获取任务信息（保持不变）
            AlertTask alertTask = alertTaskService.selectAlertTaskById(id);
            if (alertTask == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "未获取到处置信息");
                return;
            }

            // 3. 处理文件路径（根据fileName匹配对应路径）
            String filePath = alertTask.getCannotMeetFilePath();
            if (StringUtils.isEmpty(filePath)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
                return;
            }

            // 处理可能包含在数组格式中的文件路径（去除首尾的[]）
            if (filePath.startsWith("[") && filePath.endsWith("]")) {
                filePath = filePath.substring(1, filePath.length() - 1);
            }
            // 分割多个文件路径为列表（例如 ["路径1", "路径2"] 分割为数组）
            String[] allFilePaths = filePath.split(",");
            List<String> validPaths = new ArrayList<>();
            for (String path : allFilePaths) {
                String trimmedPath = path.trim();
                if (!StringUtils.isEmpty(trimmedPath)) {
                    validPaths.add(trimmedPath);
                }
            }

            // 根据前端传入的fileName匹配对应的文件路径
            String targetPath = null;
            for (String path : validPaths) {
                // 提取路径中的文件名（例如从"/a/b/c.pdf"中提取"c.pdf"）
                String pathFileName = new File(path).getName();
                // 匹配前端传入的fileName（注意：需确保前端传入的文件名与实际一致）
                if (pathFileName.equals(fileName)) {
                    targetPath = path;
                    break;
                }
            }

            // 如果未匹配到对应文件
            if (targetPath == null) {
                log.error("未找到文件名对应的路径，fileName: {}", fileName);
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
                return;
            }
            filePath = targetPath; // 确定最终要下载的文件路径

            // 4. 构造真实文件路径并校验
            // 数据库中相对路径，如：/profile/cannotMeet/2025/09/17/wtf.pdf
            // 实际的文件路径：D:/ruoyi/uploadPath/cannotMeet/2025/09/17/wtf.pdf
            String relativePath = extractRelativePath(filePath);
            File realFile = new File(uploadDir, relativePath); // 替代字符串拼接，更安全
            String realFileCanonicalPath = realFile.getCanonicalPath();

            // 校验路径是否在安全目录内（防止路径遍历攻击）
            if (!realFileCanonicalPath.startsWith(uploadDirCanonicalPath + File.separator)) {
                log.error("文件路径超出安全目录范围，尝试访问: {}", realFileCanonicalPath);
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "文件访问被拒绝");
                return;
            }

            // 检查文件是否存在
            if (!realFile.exists() || !realFile.isFile()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
                return;
            }
            // 5. 下载文件
            String actualFileName = realFile.getName();
            log.info("开始下载文件: {}", actualFileName);

            // 设置响应头
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(actualFileName, "UTF-8"));

            // 流式传输文件
            try (FileInputStream fis = new FileInputStream(realFile);
                 ServletOutputStream os = response.getOutputStream()) {

                byte[] buffer = new byte[1024];
                int length;
                while ((length = fis.read(buffer)) > 0) {
                    os.write(buffer, 0, length);
                }
                os.flush();
                log.info("文件下载完成: {}", actualFileName);
            }
        } catch (IllegalArgumentException e) {
            log.error("参数校验失败: {}", e.getMessage());
            if (!response.isCommitted()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            }
        }catch (Exception e) {
            log.error("下载文件失败，fileName：{}", fileName, e);
            if (!response.isCommitted()) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "下载文件失败: " + e.getMessage());
            }
        }
    }

    /**
     * 检查AlertTask对象是否包含有效数据
     * @param alertTask
     * @return
     */
    private boolean hasAlertTaskData(AlertTask alertTask) {
        return alertTask.getDisposalMethod() != null
                || alertTask.getFeedbackStatus() != null
                || alertTask.getPhoneContactResult() != null
                || alertTask.getNoPhoneContactReason() != null
                || alertTask.getFeedbackResult() != null
                || alertTask.getInterceptAmount() != null
                || alertTask.getMeetResult() != null
                || alertTask.getMeetDutyUnit() != null
                || alertTask.getMeetDutyOfficer() != null
                || alertTask.getMeetAddress() != null
                || alertTask.getNoMeetReason() != null
                || alertTask.getCannotMeetFilePath() != null
                || alertTask.getCheatedType() != null
                || alertTask.getIsReport() != null
                || alertTask.getCheatedAmount() != null
                || alertTask.getRemark() != null;
    }

    /**
     * 提取相对路径
     */
    private String extractRelativePath(String filePath) {
        int index = filePath.indexOf(CANNOTMEETPATTERN);
        if (index >= 0) {
            return filePath.substring(index);
        }
        return filePath;
    }
}
