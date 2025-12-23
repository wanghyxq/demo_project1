package com.ruoyi.alert.domain;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.ruoyi.alert.serialize.MobileBase64Serializer;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.*;

import javax.persistence.*;


/**
 * 用户预警信息对象 user_alert
 *
 * @author why
 * @date 2025-08-28
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAlert extends BaseEntity {

    /** 自增主键ID */
    @Excel(name = "序号")
    private Long id;

    /** 手机号码 */
    @Excel(name = "手机号码")
    @Column(name = "msisdn")
    @JsonSerialize(using = MobileBase64Serializer.class)
    private String msisdn;

    /** 号段归属地 */
    @Excel(name = "号段归属地")
    @Column(name = "city")
    private String city;

    /** 网址大类 */
    @Excel(name = "网址大类")
    @Column(name = "type")
    private String type;

    /** 网址域名 */
    @Excel(name = "网址域名")
    @Column(name = "host")
    private String host;

    /** 应用名称 */
    @Excel(name = "应用名称")
    @Column(name = "cn_name")
    private String cnName;

    /** 网址小类英文编码 */
    @Excel(name = "网址小类英文编码")
    @Column(name = "subcat")
    private String subcat;

    /** 协议类型: HTTP/HTTPS/GEN/DNS */
    @Excel(name = "协议类型: HTTP/HTTPS/GEN/DNS")
    @Column(name = "protocol")
    private String protocol;

    /** 日志条数 */
    @Excel(name = "日志条数")
    @Column(name = "cnt")
    private Long cnt;

    /** 起始时间: YYYY-MM-DD hh:mm:ss */
    @Excel(name = "起始时间: YYYY-MM-DD hh:mm:ss")
    @Column(name = "start_time")
    private String startTime;

    /** 截止时间: YYYY-MM-DD hh:mm:ss */
    @Excel(name = "截止时间: YYYY-MM-DD hh:mm:ss")
    @Column(name = "end_time")
    private String endTime;

    /** 基站地市 */
    @Excel(name = "基站地市")
    @Column(name = "base_city")
    private String baseCity;

    /** 基站区县 */
    @Excel(name = "基站区县")
    @Column(name = "base_coutry")
    private String baseCoutry;

    /** 基站区县id */
    @Column(name = "dept_id")
    private Integer deptId;

    /** 基站区县行政区划编码 */
    @Excel(name = "基站区县行政区划编码")
    @Column(name = "base_adcode")
    private String baseAdcode;

    /** 基站乡镇街道 */
    @Excel(name = "基站乡镇街道")
    @Column(name = "base_town")
    private String baseTown;

    /** 基站乡镇街道行政区划编码 */
    @Excel(name = "基站乡镇街道行政区划编码")
    @Column(name = "base_towncode")
    private String baseTowncode;

    /** 数据周期: YYMMDDHH */
    @Excel(name = "数据周期")
    @Column(name = "data_term")
    private String dataTerm;

    /** 数据导入时间 */
    @Column(name = "import_time")
    private java.time.LocalDateTime importTime;

    /** 原始文件名 */
    @Column(name = "source_file")
    private String sourceFile;

    /**
     * 实体保存前自动设置导入时间
     */
    @PrePersist
    public void prePersist() {
        this.importTime = java.time.LocalDateTime.now();
    }
}
