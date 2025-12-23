package com.ruoyi.alert.domain;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.ruoyi.alert.serialize.MobileBase64Serializer;
import com.ruoyi.common.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 详细信息返回VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetailInfoVO {

    /** 自增主键ID */
    @Excel(name = "序号")
    private Long id;

    /** 手机号码 */
    @Excel(name = "手机号码")
    @JsonSerialize(using = MobileBase64Serializer.class)
    private String msisdn;

    /** 号段归属地 */
    @Excel(name = "号段归属地")
    private String city;

    /** 网址大类 */
    @Excel(
            name = "网址大类"
//            combo = "虚假投资APP,虚假赌博APP,虚假贷款APP,仿冒公检法APP,网络刷单APP,手机木马APP,裸聊诈骗APP,山寨仿冒APP,共享屏幕诈骗APP,虚假投资诈骗网址,虚假赌博诈骗网址,购物退款诈骗网址,中奖诈骗网址,钓鱼仿冒网址,虚假贷款网址,冒充客服诈骗网址,虚假征信诈骗网址,网游道具虚假交易网址,网络刷单网址,仿冒公检法主控网址,手机木马主控网址,跑分诈骗网址,裸聊诈骗后台网址,共享屏幕APP加密下载网址,涉诈APP加密下载网址,涉诈APP主控网址,共享屏幕主控网址,高危动态代理网址,高危聊天APP主控网址",
//            readConverterExp = "1=虚假投资APP,2=虚假赌博APP,3=虚假贷款APP,4=仿冒公检法APP,5=网络刷单APP,6=手机木马APP,7=裸聊诈骗APP,8=山寨仿冒APP,9=共享屏幕诈骗APP,10=虚假投资诈骗网址,11=虚假赌博诈骗网址,12=购物退款诈骗网址,13=中奖诈骗网址,14=钓鱼仿冒网址,15=虚假贷款网址,16=冒充客服诈骗网址,17=虚假征信诈骗网址,18=网游道具虚假交易网址,19=网络刷单网址,20=仿冒公检法主控网址,21=手机木马主控网址,22=跑分诈骗网址,23=裸聊诈骗后台网址,24=共享屏幕APP加密下载网址,25=涉诈APP加密下载网址,26=涉诈APP主控网址,27=共享屏幕主控网址,28=高危动态代理网址,29=高危聊天APP主控网址"
    )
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

    /** 协议类型: HTTP/HTTPS/GEN/DNS */
    @Excel(
            name = "协议类型"
//            combo = "HTTP,HTTPS,GEN,DNS",
//            readConverterExp = "HTTP=HTTP,HTTPS=HTTPS,GEN=GEN,DNS=DNS"
    )
    private String protocol;

    /** 日志条数 */
    @Excel(name = "日志条数")
    private Long cnt;

    /** 起始时间: YYYY-MM-DD hh:mm:ss */
    @Excel(name = "起始时间", width = 20)  // 起始时间: YYYY-MM-DD hh:mm:ss
    private String startTime;

    /** 截止时间: YYYY-MM-DD hh:mm:ss */
    @Excel(name = "截止时间", width = 20)  // 截止时间: YYYY-MM-DD hh:mm:ss
    private String endTime;

    /** 基站地市 */
    @Excel(name = "基站地市")
    private String baseCity;

    /** 基站区县 */
    @Excel(
            name = "基站区县"
//            combo = "信州区,广信区,广丰区,铅山县,玉山县,德兴市,横峰县,弋阳县,婺源县,万年县,鄱阳县,余干县,三清山风景名胜区,上饶经济技术开发区",
//            readConverterExp = "1=信州区,2=广信区,3=广丰区,4=铅山县,5=玉山县,6=德兴市,7=横峰县,8=弋阳县,9=婺源县,10=万年县,11=鄱阳县,12=余干县,13=三清山风景名胜区,14=上饶经济技术开发区"
    )
    private String baseCoutry;

    /** 基站区县行政区划编码 */
    @Excel(name = "基站区县行政区划编码")
    private String baseAdcode;

    /** 基站乡镇街道 */
    @Excel(name = "基站乡镇街道")
    private String baseTown;

    /** 基站乡镇街道行政区划编码 */
    @Excel(name = "基站乡镇街道行政区划编码")
    private String baseTowncode;


    /** 处置方式（1:电话, 2:短信, 3:上门预警） */
    @Excel(
            name = "处置方式",
            combo = "电话,短信,上门预警,未知",
            readConverterExp = "1=电话,2=短信,3=上门预警,other=未知"
    )
    private Integer disposalMethod;

    /** 反馈情况（1:已电话联系, 2:未电话联系, 3:已发预警短信） */
    @Excel(
            name = "反馈情况",
            combo = "已电话联系,未电话联系,已发预警短信",
            readConverterExp = "1=已电话联系,2=未电话联系,3=已发预警短信"
    )
    private Integer feedbackStatus;

    /** 电话联系结果（1:接到欺诈信息, 2:未接到欺诈信息, 3:事主表达态度模糊, 4:事主未反馈任何信息） */
    @Excel(
            name = "电话联系结果",
            combo = "接到欺诈信息,未接到欺诈信息,事主表达态度模糊,事主未反馈任何信息",
            readConverterExp = "1=接到欺诈信息,2=未接到欺诈信息,3=事主表达态度模糊,4=事主未反馈任何信息"
    )
    private Integer phoneContactResult;

    /** 未电话联系原因（1:拒接, 2:空号） */
    @Excel(
            name = "未电话联系原因",
            combo = "拒接,空号",
            readConverterExp = "1=拒接,2=空号"
    )
    private Integer noPhoneContactReason;

    /** 反馈结果（1:未被骗, 2:已被骗, 3:未知, 4:回访） */
    @Excel(
            name = "反馈结果",
            combo = "未被骗,已被骗,未知,回访",
            readConverterExp = "1=未被骗,2=已被骗,3=未知,4=回访"
    )
    private Integer feedbackResult;

    /** 拦截金额 */
    @Excel(
            name = "拦截金额",
            cellType = Excel.ColumnType.NUMERIC,
            scale = 2
    )
    private BigDecimal interceptAmount;

    /** 见面结果（1:成功见面, 2:暂未见面, 3:无法见到本人） */
    @Excel(
            name = "见面结果",
            combo = "成功见面,暂未见面,无法见到本人",
            readConverterExp = "1=成功见面,2=暂未见面,3=无法见到本人"
    )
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

    /** 无法见面的文件 */
    @Excel(name = "无法见面的文件")
    private String cannotMeetFilePath;

    /** 是否回访（0:否, 1:是） */
    @Excel(
            name = "是否回访",
            combo = "否,是",
            readConverterExp = "0=否,1=是"
    )
    private Integer isFollowUp;

    /** 被骗类型（1:预警对象已经知道被诈骗, 2:预警对象经劝阻后醒悟） */
    @Excel(
            name = "被骗类型",
            combo = "预警对象已经知道被诈骗,预警对象经劝阻后醒悟",
            readConverterExp = "1=预警对象已经知道被诈骗,2=预警对象经劝阻后醒悟"
    )
    private Integer cheatedType;

    /** 是否报案（0:否, 1:是） */
    @Excel(
            name = "是否报案",
            combo = "否,是",
            readConverterExp = "0=否,1=是"
    )
    private Integer isReport;

    /** 被骗金额 */
    @Excel(
            name = "被骗金额",
            cellType = Excel.ColumnType.NUMERIC,
            scale = 2
    )
    private BigDecimal cheatedAmount;

    /** 备注 */
    @Excel(name = "备注", width = 30)
    private String remark;
}
