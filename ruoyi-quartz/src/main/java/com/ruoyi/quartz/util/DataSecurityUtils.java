package com.ruoyi.quartz.util;

import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.quartz.domain.SysJob;
import com.ruoyi.quartz.domain.SysJobLog;
import org.springframework.web.util.HtmlUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 数据安全处理工具类（防XSS+敏感信息脱敏）
 */
public class DataSecurityUtils {

    /**
     * HTML转义（防XSS）：将特殊字符（<、>、&等）转为实体字符
     */
    public static String escapeHtml(String value) {
        if (value == null) {
            return null;
        }
        return HtmlUtils.htmlEscape(value);
    }

    /**
     * 净化SysJobLog列表，对所有字符串字段进行HTML转义
     */
    public static List<SysJobLog> sanitizeJobLogList(List<SysJobLog> jobLogList) {
        if (jobLogList == null || jobLogList.isEmpty()) {
            return jobLogList;
        }
        for (SysJobLog jobLog : jobLogList) {
            // 1. 处理SysJobLog自身的字符串字段
            // 任务名称（高风险，前端直接展示）
            if (jobLog.getJobName() != null) {
                jobLog.setJobName(DataSecurityUtils.escapeHtml(jobLog.getJobName()));
            }
            // 任务组名
            if (jobLog.getJobGroup() != null) {
                jobLog.setJobGroup(DataSecurityUtils.escapeHtml(jobLog.getJobGroup()));
            }
            // 调用目标字符串（可能包含类名/方法名，需转义）
            if (jobLog.getInvokeTarget() != null) {
                jobLog.setInvokeTarget(DataSecurityUtils.escapeHtml(jobLog.getInvokeTarget()));
            }
            // 日志信息（高风险，可能包含大量执行详情）
            if (jobLog.getJobMessage() != null) {
                jobLog.setJobMessage(DataSecurityUtils.escapeHtml(jobLog.getJobMessage()));
            }
            // 执行状态（字符串类型，需转义）
            if (jobLog.getStatus() != null) {
                jobLog.setStatus(DataSecurityUtils.escapeHtml(jobLog.getStatus()));
            }
            // 异常信息（高风险，可能包含堆栈信息，含特殊字符）
            if (jobLog.getExceptionInfo() != null) {
                jobLog.setExceptionInfo(DataSecurityUtils.escapeHtml(jobLog.getExceptionInfo()));
            }
            if (jobLog.getCreateBy() != null) {
                jobLog.setCreateBy(DataSecurityUtils.escapeHtml(jobLog.getCreateBy()));
            }
            if (jobLog.getUpdateBy() != null) {
                jobLog.setUpdateBy(DataSecurityUtils.escapeHtml(jobLog.getUpdateBy()));
            }
            if (jobLog.getRemark() != null) { // 若BaseEntity包含remark字段
                jobLog.setRemark(DataSecurityUtils.escapeHtml(jobLog.getRemark()));
            }
        }
        return jobLogList;
    }

    /**
     * 净化SysJob列表，对所有字符串字段进行HTML转义
     */
    public static List<SysJob> sanitizeJobList(List<SysJob> jobList) {
        if (jobList == null || jobList.isEmpty()) {
            return jobList;
        }
        for (SysJob job : jobList) {
            // 1. 处理SysJob自身的字符串字段
            // 任务名称（高风险，前端直接展示）
            if (job.getJobName() != null) {
                job.setJobName(DataSecurityUtils.escapeHtml(job.getJobName()));
            }
            // 任务组名
            if (job.getJobGroup() != null) {
                job.setJobGroup(DataSecurityUtils.escapeHtml(job.getJobGroup()));
            }
            // 调用目标字符串（可能包含类名/方法名，需转义）
            if (job.getInvokeTarget() != null) {
                job.setInvokeTarget(DataSecurityUtils.escapeHtml(job.getInvokeTarget()));
            }
            // Cron执行表达式（可能包含特殊字符，需转义）
            if (job.getCronExpression() != null) {
                job.setCronExpression(DataSecurityUtils.escapeHtml(job.getCronExpression()));
            }
            // 计划策略
            if (job.getMisfirePolicy() != null) {
                job.setMisfirePolicy(DataSecurityUtils.escapeHtml(job.getMisfirePolicy()));
            }
            // 并发执行标识
            if (job.getConcurrent() != null) {
                job.setConcurrent(DataSecurityUtils.escapeHtml(job.getConcurrent()));
            }
            // 任务状态
            if (job.getStatus() != null) {
                job.setStatus(DataSecurityUtils.escapeHtml(job.getStatus()));
            }
            if (job.getCreateBy() != null) {
                job.setCreateBy(DataSecurityUtils.escapeHtml(job.getCreateBy()));
            }
            if (job.getUpdateBy() != null) {
                job.setUpdateBy(DataSecurityUtils.escapeHtml(job.getUpdateBy()));
            }
            if (job.getRemark() != null) { // 若BaseEntity包含remark字段
                job.setRemark(DataSecurityUtils.escapeHtml(job.getRemark()));
            }
        }
        return jobList;
    }
}