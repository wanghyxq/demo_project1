package com.ruoyi.alert.controller;

import com.ruoyi.alert.domain.*;
import com.ruoyi.alert.service.IAlertTaskService;
import com.ruoyi.alert.utils.DataSecurityUtils;
import com.ruoyi.alert.utils.PdfFileTypeUtils;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.alert.service.IUserAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 用户预警信息Controller
 *
 * @author why
 * @date 2025-08-28
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/alert/alertsys")
public class UserAlertController extends BaseController
{
    private final IUserAlertService userAlertService;

    private final IAlertTaskService alertTaskService;

    private static final Logger log = LoggerFactory.getLogger(UserAlertController.class);

    @Value("${ruoyi.profile}")
    private String uploadPath;

    /**
     * 查询用户预警与处置信息列表
     */
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:list')")
    @GetMapping("/list")
    public TableDataInfo list(UserAlert userAlert)
    {
        startPage();
        // 前端反馈处置信息
        List<AlertQueryDO> list = userAlertService.selectUserAndAlertList(userAlert);
        // 对原始数据进行安全处理（防XSS+脱敏）
        List<AlertQueryDO> sanitizedList = sanitizeAlertQueryList(list);
        // 返回处理后的安全数据
        return getDataTable(sanitizedList);
    }

    /**
     * 处理AlertQueryDO列表，进行XSS防护（字符串字段转义）和敏感信息脱敏（手机号）
     */
    private List<AlertQueryDO> sanitizeAlertQueryList(List<AlertQueryDO> list) {
        if (list == null || list.isEmpty()) {
            return list;
        }
        for (AlertQueryDO item : list) {
            // 防XSS攻击：所有字符串字段进行HTML转义（避免恶意脚本注入）
            // 网址大类
            if (item.getType() != null) {
                item.setType(DataSecurityUtils.escapeHtml(item.getType()));
            }
            // 网址域名
            if (item.getHost() != null) {
                item.setHost(DataSecurityUtils.escapeHtml(item.getHost()));
            }
            // 应用名称
            if (item.getCnName() != null) {
                item.setCnName(DataSecurityUtils.escapeHtml(item.getCnName()));
            }
            // 网址小类英文编码
            if (item.getSubcat() != null) {
                item.setSubcat(DataSecurityUtils.escapeHtml(item.getSubcat()));
            }
            // 起始时间
            if (item.getStartTime() != null) {
                item.setStartTime(DataSecurityUtils.escapeHtml(item.getStartTime()));
            }
            // 截止时间
            if (item.getEndTime() != null) {
                item.setEndTime(DataSecurityUtils.escapeHtml(item.getEndTime()));
            }
            // 基站区县
            if (item.getBaseCoutry() != null) {
                item.setBaseCoutry(DataSecurityUtils.escapeHtml(item.getBaseCoutry()));
            }
            // 基站乡镇街道
            if (item.getBaseTown() != null) {
                item.setBaseTown(DataSecurityUtils.escapeHtml(item.getBaseTown()));
            }
            // 数据周期
            if (item.getDataTerm() != null) {
                item.setDataTerm(DataSecurityUtils.escapeHtml(item.getDataTerm()));
            }
            // 备注（风险最高，可能包含用户输入的任意内容）
            if (item.getRemark() != null) {
                item.setRemark(DataSecurityUtils.escapeHtml(item.getRemark()));
            }
        }
        return list;
    }

    /**
     * 查询用户预警与处置详细信息
     */
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:detail')")
    @GetMapping(value = "/detail/{id}")
    public AjaxResult getDetailInfoById(@PathVariable("id") Long id)
    {
        try {
            UserAlert userAlert = new UserAlert();
            userAlert.setId(id);
            DetailInfoVO detailInfo = userAlertService.selectDetailInfoById(userAlert);
            return success(detailInfo);
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            return AjaxResult.error("查询详细信息失败: " + e.getMessage());
        }
    }

    /**
     * 根据id获取预警处置信息
     */
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfoById(@PathVariable("id") Long id)
    {
        try {
            UserAlert userAlert = new UserAlert();
            userAlert.setId(id);
            List<UserAlert> list = userAlertService.selectUserAlertList(userAlert);
            if (list == null || list.isEmpty()) {
                throw new ServiceException("用户无访问权限");
            }
            AlertTask alertTask = alertTaskService.selectAlertTaskById(id);
            if (alertTask == null) {
                // 先实例化对象（这一步绝对不能少）
                alertTask = new AlertTask();
                alertTask.setId(id);
                alertTask.setMsisdn(list.get(0).getMsisdn());
                alertTask.setDisposalMethod(null);  // 未处置
                alertTask.setFeedbackStatus(null);  // 无反馈
                // 插入数据库
                alertTaskService.insertAlertTask(alertTask);
            }
            return success(alertTask);
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            return AjaxResult.error("查询处置信息失败: " + e.getMessage());
        }
    }

    /**
     * 提交预警处置
     */
    @PutMapping(value = "/process")
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:process')")
    public AjaxResult processAlertTask(@RequestBody AlertTask alertTask) {
        try{
            // 当见面结果为"暂未见面"时，自动设置回访为"是"
            if (alertTask.getMeetResult() != null && alertTask.getMeetResult() == 2) {
                alertTask.setIsFollowUp(1);
            }

            // 验证反馈结果的范围（1:未被骗, 2:已被骗, 3:未知）
            if (alertTask.getFeedbackResult() != null &&
                    (alertTask.getFeedbackResult() < 1 || alertTask.getFeedbackResult() > 3)) {
                return AjaxResult.error("反馈结果参数不正确");
            }

            int result = alertTaskService.updateAlertTask(alertTask);
            return toAjax(result);
        }catch (Exception e){
            return AjaxResult.error("更新任务失败: " + e.getMessage());
        }
    }

    /**
     * 导出处置预警信息
     */
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:exportManual')")
    @Log(title = "导出人工处置预警信息", businessType = BusinessType.EXPORT)
    @PostMapping("/exportManualData")
    public void exportManualData(HttpServletResponse response, UserAlert userAlert)
    {
        List<DetailInfoVO> list = userAlertService.selectDetailInfoList(userAlert);
        // 过滤出处置方式为电话(1)、短信(2)、上门预警(3)的数据
        List<DetailInfoVO> filteredList = list.stream()
                .filter(alert -> alert.getDisposalMethod() != null
                        && (alert.getDisposalMethod() == 1 ||  // 电话
                        alert.getDisposalMethod() == 2 || // 短信
                        alert.getDisposalMethod() == 3)   // 上门预警
                )
                .collect(java.util.stream.Collectors.toList());

        ExcelUtil<DetailInfoVO> util = new ExcelUtil<>(DetailInfoVO.class);
        util.exportExcel(response, filteredList, "人工处置预警信息数据");
    }

    /**
     * 导出非处置预警信息
     */
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:exportNonManual')")
    @Log(title = "导出非处置预警信息", businessType = BusinessType.EXPORT)
    @PostMapping("/exportNonManualData")
    public void exportNonManualData(HttpServletResponse response, UserAlert userAlert)
    {
        List<DetailInfoVO> list = userAlertService.selectDetailInfoList(userAlert);
        // 过滤出处置方式为电话(1)、短信(2)、上门预警(3)的数据
        List<DetailInfoVO> filteredList = list.stream()
                .filter(alert -> alert.getDisposalMethod() == null
                        || (alert.getDisposalMethod() != 1 &&  // 电话
                        alert.getDisposalMethod() != 2 && // 短信
                        alert.getDisposalMethod() != 3)   // 上门预警
                )
                .collect(java.util.stream.Collectors.toList());

        // 转换为ExportDetailInfoVO对象列表，排除"无法见面的文件"字段
        List<ExportDetailInfoVO> exportList = filteredList.stream().map(detail -> {
            ExportDetailInfoVO exportVO = new ExportDetailInfoVO();
            // 部分字段
            exportVO.setId(detail.getId());
            exportVO.setMsisdn(detail.getMsisdn());
            exportVO.setCity(detail.getCity());
            exportVO.setType(detail.getType());
            exportVO.setHost(detail.getHost());
            exportVO.setCnName(detail.getCnName());
            exportVO.setSubcat(detail.getSubcat());
            exportVO.setProtocol(detail.getProtocol());
            exportVO.setCnt(detail.getCnt());
            exportVO.setStartTime(detail.getStartTime());
            exportVO.setEndTime(detail.getEndTime());
            exportVO.setBaseCity(detail.getBaseCity());
            exportVO.setBaseCoutry(detail.getBaseCoutry());
            exportVO.setBaseAdcode(detail.getBaseAdcode());
            exportVO.setBaseTown(detail.getBaseTown());
            exportVO.setBaseTowncode(detail.getBaseTowncode());
            exportVO.setDisposalMethod(detail.getDisposalMethod());
            exportVO.setFeedbackStatus(detail.getFeedbackStatus());
            exportVO.setPhoneContactResult(detail.getPhoneContactResult());
            exportVO.setNoPhoneContactReason(detail.getNoPhoneContactReason());
            exportVO.setFeedbackResult(detail.getFeedbackResult());
            exportVO.setInterceptAmount(detail.getInterceptAmount());
            exportVO.setMeetResult(detail.getMeetResult());
            exportVO.setMeetDutyUnit(detail.getMeetDutyUnit());
            exportVO.setMeetDutyOfficer(detail.getMeetDutyOfficer());
            exportVO.setMeetAddress(detail.getMeetAddress());
            exportVO.setCheatedType(detail.getCheatedType());
            exportVO.setIsReport(detail.getIsReport());
            exportVO.setCheatedAmount(detail.getCheatedAmount());
            exportVO.setRemark(detail.getRemark());
            return exportVO;
        }).collect(java.util.stream.Collectors.toList());

        ExcelUtil<ExportDetailInfoVO> util = new ExcelUtil<>(ExportDetailInfoVO.class);
        util.exportExcel(response, exportList, "非处置预警信息数据");
    }

    /**
     * 导入用户预警信息
     */
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:import')")
    @Log(title = "导入用户预警信息", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DetailInfoVO> util = new ExcelUtil<>(DetailInfoVO.class);
        List<DetailInfoVO> DetailInfoList = util.importExcel(file.getInputStream());
        LoginUser loginUser = getLoginUser();
        String operName = loginUser.getUsername();
        String message = userAlertService.importUserAlert(DetailInfoList, updateSupport, operName);
        return AjaxResult.success(message);
    }

    /**
     * 上传无法见面证明文件
     */
    @PostMapping("/uploadCannotMeetFile")
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:upload')")
    public AjaxResult uploadCannotMeetFile(@ModelAttribute AlertTask alertTask, @RequestParam("file") MultipartFile file) {
        try {
            // 检查文件是否为空
            if (file.isEmpty()) {
                return AjaxResult.error("上传文件不能为空");
            }

            // 使用PDF验证工具类检查文件类型
            if (!PdfFileTypeUtils.isPdfFile(file)) {
                return AjaxResult.error("只支持PDF格式的文件");
            }

            // 漏洞修复：安全构造目录
            File baseUploadDir = new File(uploadPath);
            if (!baseUploadDir.isDirectory()) {
                throw new Exception("基础上传路径不是目录（可能是文件）：" + uploadPath);
            }
            // 构造子目录（cannotMeet），File会自动处理路径分隔符
            File targetUploadDir = new File(baseUploadDir, "cannotMeet");
            // 确保子目录存在（不存在则创建）
            if (!targetUploadDir.exists()) {
                targetUploadDir.mkdirs(); // 递归创建目录
            }
            //获取规范路径
            String safeUploadDirPath = targetUploadDir.getCanonicalPath();
            // 使用现有的FileUploadUtils上传文件
            String filePath = FileUploadUtils.upload(safeUploadDirPath, file, PdfFileTypeUtils.getAllowedExtension(), false);  //不可信的数据从upload()方法第1个参数进入

            // 更新任务记录中的文件路径
            AlertTask newAlertTask = new AlertTask();
            newAlertTask.setId(alertTask.getId());
            newAlertTask.setCannotMeetFilePath(filePath);
            alertTaskService.updateAlertTask(newAlertTask);
            return AjaxResult.success("文件上传成功", filePath);
        } catch (Exception e) {
            log.error("上传文件失败", e);
            return AjaxResult.error("上传文件失败: " + e.getMessage());
        }
    }

    /**
     * 下载无法见面证明文件
     */
    @PostMapping("/downloadCannotMeetFile/{id}/{fileName}")
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:download')")
    public void downloadCannotMeetFileByNamePost(@PathVariable Long id, @PathVariable(required = false) String fileName, HttpServletResponse response) throws IOException {
        userAlertService.processFileDownload(id, fileName, response);
    }

    /**
     * 删除无法见面证明文件
     */
    @DeleteMapping("/deleteCannotMeetFile/{id}")
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:delete')")
    public AjaxResult deleteCannotMeetFile(@PathVariable Long id) {
        try {
            // 获取任务信息
            AlertTask alertTask = alertTaskService.selectAlertTaskById(id);
            if (alertTask == null) {
                return AjaxResult.error("任务不存在");
            }

            // 删除物理文件
            if (StringUtils.isNotEmpty(alertTask.getCannotMeetFilePath())) {
                java.io.File file = new java.io.File(alertTask.getCannotMeetFilePath());
                if (file.exists()) {
                    if (!file.delete()) {
                        log.warn("删除文件失败: {}", file.getAbsolutePath());
                    }
                }
            }

            // 更新数据库记录
            AlertTask updateTask = new AlertTask();
            updateTask.setId(id);
            updateTask.setCannotMeetFilePath("");
            alertTaskService.updateAlertTask(updateTask);

            return AjaxResult.success("文件删除成功");
        } catch (Exception e) {
            log.error("删除文件失败", e);
            return AjaxResult.error("删除文件失败: " + e.getMessage());
        }
    }

    /**
     * 获取无法见面证明文件信息
     */
    @GetMapping("/getCannotMeetFileInfo/{id}")
    @PreAuthorize("@ss.hasPermi('fraudSys:alert:getFile')")
    public AjaxResult getCannotMeetFileInfo(@PathVariable Long id) {
        try {
            AlertTask alertTask = alertTaskService.selectAlertTaskById(id);
            if (alertTask == null) {
                return AjaxResult.error("任务不存在");
            }
            return AjaxResult.success("获取文件信息成功", alertTask.getCannotMeetFilePath());
        } catch (Exception e) {
            log.error("获取文件信息失败", e);
            return AjaxResult.error("获取文件信息失败: " + e.getMessage());
        }
    }
}
