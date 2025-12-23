package com.ruoyi.alert.domain;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.ruoyi.alert.serialize.MobileBase64Serializer;
import com.ruoyi.common.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertQueryDO {

    /** 自增主键ID */
    @Excel(name = "序号")
    private Long id;

    /** 手机号码 */
    @Excel(name = "手机号码")
    @JsonSerialize(using = MobileBase64Serializer.class)
    private String msisdn;

    /** 网址大类 */
    @Excel(name = "网址大类")
    private String type;

    /** 网址域名 */
    @Excel(name = "网址域名")
    private String host;

    /** 应用名称 */
    @Excel(name = "应用名称")
    private String cnName;

    /** 网址小类英文编码 */
    @Excel(name = "网址小类英文编码")
    private String subcat;

    /** 日志条数 */
    @Excel(name = "日志条数")
    private Long cnt;

    /** 起始时间: YYYY-MM-DD hh:mm:ss */
    @Excel(name = "起始时间")  // 起始时间: YYYY-MM-DD hh:mm:ss
    private String startTime;

    /** 截止时间: YYYY-MM-DD hh:mm:ss */
    @Excel(name = "截止时间")  // 截止时间: YYYY-MM-DD hh:mm:ss
    private String endTime;

    /** 基站区县 */
    @Excel(name = "区县")  // 基站区县
    private String baseCoutry;

    /** 基站乡镇街道 */
    @Excel(name = "乡镇街道")  // 基站乡镇街道
    private String baseTown;

    /** 处置方式（1:电话, 2:短信, 3:上门预警） */
    @Excel(name = "处置方式", readConverterExp = "1=电话,2=短信,3=上门预警,other=未知")
    private Integer disposalMethod;

    /** 反馈情况（1:已电话联系, 2:未电话联系, 3:已发预警短信） */
    @Excel(name = "反馈情况")
    private Integer feedbackStatus;

    /** 未电话联系原因（1:拒接, 2:空号） */
    @Excel(name = "未电话联系原因")
    private Integer noPhoneContactReason;

    /** 反馈结果（1:未被骗, 2:已被骗, 3:未知, 4:回访） */
    @Excel(name = "反馈结果")
    private Integer feedbackResult;

    /** 数据周期 */
    @Excel(name = "数据周期")
    private String dataTerm;

    /** 拦截金额 */
    @Excel(name = "拦截金额")
    private BigDecimal interceptAmount;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    // 新增：获取处置方式的文字描述
    public String getDisposalMethodText() {
        if (disposalMethod == null) {
            return "未知";
        }
        switch (disposalMethod) {
            case 1: return "电话";
            case 2: return "短信";
            case 3: return "上门预警";
            default: return "未知";
        }
    }

    // 新增：获取反馈情况的文字描述
    public String getFeedbackStatusText() {
        if (feedbackStatus == null) {
            return "";
        }
        switch (feedbackStatus) {
            case 1: return "已电话联系";
            case 2: return "未电话联系";
            case 3: return "已发预警短信";
            default: return "未知";
        }
    }

    // 新增：获取未电话联系原因的文字描述
    public String getNoPhoneContactReasonText() {
        if (noPhoneContactReason == null) {
            return "";
        }
        switch (noPhoneContactReason) {
            case 1: return "拒接";
            case 2: return "空号";
            default: return "未知";
        }
    }

    // 新增：获取反馈结果的文字描述
    public String getFeedbackResultText() {
        if (feedbackResult == null) {
            return "";
        }
        switch (feedbackResult) {
            case 1: return "未被骗";
            case 2: return "已被骗";
            case 3: return "未知";
            case 4: return "回访";
            default: return "未知";
        }
    }
}
