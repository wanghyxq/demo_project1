package com.ruoyi.alert.domain;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.ruoyi.common.annotation.Excel;
import java.math.BigDecimal;

/**
 * 预警任务处理信息对象 alert_task
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 关联的用户预警手机号 */
    private String msisdn;

    /** 处置方式（1:电话, 2:短信, 3:上门预警） */
    @Excel(name = "处置方式")
    private Integer disposalMethod;

    /** 反馈情况（1:已电话联系, 2:未电话联系, 3:已发预警短信） */
    @Excel(name = "反馈情况")
    private Integer feedbackStatus;

    /** 电话联系结果（1:接到欺诈信息, 2:未接到欺诈信息, 3:事主表达态度模糊, 4:事主未反馈任何信息） */
    @Excel(name = "电话联系结果")
    private Integer phoneContactResult;

    /** 未电话联系原因（1:拒接, 2:空号） */
    @Excel(name = "未电话联系原因")
    private Integer noPhoneContactReason;

    /** 反馈结果（1:未被骗, 2:已被骗, 3:未知） */
    @Excel(name = "反馈结果")
    private Integer feedbackResult;

    /** 是否回访（0:否, 1:是） */
    @Excel(name = "是否回访")
    private Integer isFollowUp;

    /** 拦截金额 */
    @Excel(name = "拦截金额")
    private BigDecimal interceptAmount;

    /** 见面结果（1:成功见面, 2:暂未见面, 3:无法见到本人） */
    @Excel(name = "见面结果")
    private Integer meetResult;

    /** 见面责任单位 */
    @Excel(name = "见面责任单位")
    private String meetDutyUnit;

    /** 见面责任民警 */
    @Excel(name = "见面责任民警")
    private String meetDutyOfficer;

    /** 见面地址 */
    @Excel(name = "见面地址")
    private String meetAddress;

    /** 无法见面原因 */
    @Excel(name = "无法见面原因")
    private String noMeetReason;

    /** 无法见面文件路径 */
    @Excel(name = "无法见面的文件")
    private String cannotMeetFilePath;

    /** 被骗类型（1:预警对象已经知道被诈骗, 2:预警对象经劝阻后醒悟） */
    @Excel(name = "被骗类型")
    private Integer cheatedType;

    /** 是否报案（0:否, 1:是） */
    @Excel(name = "是否报案")
    private Integer isReport;

    /** 被骗金额 */
    @Excel(name = "被骗金额")
    private BigDecimal cheatedAmount;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 数据周期: YYMMDDHH */
    @Excel(name = "数据周期")
    private String dataTerm;

    /**
     * 设置无法见面文件路径，支持多种输入类型
     *
     * @param cannotMeetFilePath 无法见面文件路径，可以是String、String数组或其他对象类型
     */
    @JsonSetter("cannotMeetFilePath")
    public void setCannotMeetFilePath(Object cannotMeetFilePath) {
        if (cannotMeetFilePath instanceof String) {  // 根据输入对象的类型进行相应处理
            this.cannotMeetFilePath = (String) cannotMeetFilePath;
        } else if (cannotMeetFilePath instanceof String[]) {  // 如果是String数组，取第一个元素作为文件路径
            String[] array = (String[]) cannotMeetFilePath;
            this.cannotMeetFilePath = array.length > 0 ? array[0] : null;
        } else if (cannotMeetFilePath != null) {  // 其他非空对象，转换为字符串
            this.cannotMeetFilePath = cannotMeetFilePath.toString();
        } else {
            this.cannotMeetFilePath = null;  // 输入为空，设为null
        }
    }
}
