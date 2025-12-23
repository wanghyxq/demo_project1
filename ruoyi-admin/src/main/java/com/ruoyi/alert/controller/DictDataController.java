package com.ruoyi.alert.controller;

import com.ruoyi.alert.common.enums.AppNameType;
import com.ruoyi.alert.common.enums.BaseCoutryType;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

import static com.ruoyi.alert.common.enums.AppNameType.*;
import static com.ruoyi.alert.common.enums.BaseCoutryType.*;

/**
 * 字典数据控制器
 */
@RestController
@RequestMapping("/alert/alertsys/dict")
public class DictDataController extends BaseController {

    private static final String VALUE = "value";
    private static final String LABEL = "label";

    /**
     * 获取预警任务管理相关字典数据
     */
    @GetMapping("/data")
    public AjaxResult getAlertTaskDict() {
        Map<String, List<Map<String, Object>>> dictData = new HashMap<>();

        // 处置方式字典
        dictData.put("disposalMethod", Arrays.asList(
                createDictItem(1, "电话"),
                createDictItem(2, "短信"),
                createDictItem(3, "上门预警")
                ,createDictItem("", "未知")
        ));

        // 反馈情况字典
        dictData.put("feedbackStatus", Arrays.asList(
                createDictItem(1, "已电话联系"),
                createDictItem(2, "未电话联系"),
                createDictItem(3, "已发预警短信")
        ));

        // 电话联系结果字典
        dictData.put("phoneContactResult", Arrays.asList(
                createDictItem(1, "接到欺诈信息"),
                createDictItem(2, "未接到欺诈信息"),
                createDictItem(3, "事主表达态度模糊"),
                createDictItem(4, "事主未反馈任何信息")
        ));

        // 未电话联系原因字典
        dictData.put("noPhoneContactReason", Arrays.asList(
                createDictItem(1, "拒接"),
                createDictItem(2, "空号")
        ));

        // 反馈结果字典
        dictData.put("feedbackResult", Arrays.asList(
                createDictItem(1, "未被骗"),
                createDictItem(2, "已被骗"),
                createDictItem(3, "未知")
        ));

        // 是否回访字典
        dictData.put("isFollowUp", Arrays.asList(
                createDictItem(0, "无需回访"),
                createDictItem(1, "回访")
        ));

        // 见面结果字典
        dictData.put("meetResult", Arrays.asList(
                createDictItem(1, "成功见面"),
                createDictItem(2, "暂未见面"),
                createDictItem(3, "无法见到本人")
        ));

        // 被骗类型字典
        dictData.put("cheatedType", Arrays.asList(
                createDictItem(1, "预警对象已经知道被诈骗"),
                createDictItem(2, "预警对象经劝阻后醒悟")
        ));

        // 是否报案字典
        dictData.put("isReport", Arrays.asList(
                createDictItem(0, "否"),
                createDictItem(1, "是")
        ));

        // 应用名称类型字典
        dictData.put("appNameType", Arrays.asList(
                createDictItem(FAKE_INVESTMENT_APP.getValue(), FAKE_INVESTMENT_APP.getLabel()),
                createDictItem(FAKE_GAMBLING_APP.getValue(), FAKE_GAMBLING_APP.getLabel()),
                createDictItem(FAKE_LOAN_APP.getValue(), FAKE_LOAN_APP.getLabel()),
                createDictItem(FAKE_LAW_ENFORCEMENT_APP.getValue(), FAKE_LAW_ENFORCEMENT_APP.getLabel()),
                createDictItem(BRUSH_ORDER_APP.getValue(), BRUSH_ORDER_APP.getLabel()),
                createDictItem(MOBILE_TROJAN_APP.getValue(), MOBILE_TROJAN_APP.getLabel()),
                createDictItem(NUDE_CHAT_SCAM_APP.getValue(), NUDE_CHAT_SCAM_APP.getLabel()),
                createDictItem(COUNTERFEIT_APP.getValue(), COUNTERFEIT_APP.getLabel()),
                createDictItem(SCREEN_SHARING_SCAM_APP.getValue(), SCREEN_SHARING_SCAM_APP.getLabel()),
                createDictItem(FAKE_INVESTMENT_URL.getValue(), FAKE_INVESTMENT_URL.getLabel()),
                createDictItem(FAKE_GAMBLING_URL.getValue(), FAKE_GAMBLING_URL.getLabel()),
                createDictItem(SHOPPING_REFUND_URL.getValue(), SHOPPING_REFUND_URL.getLabel()),
                createDictItem(LOTTERY_SCAM_URL.getValue(), LOTTERY_SCAM_URL.getLabel()),
                createDictItem(PHISHING_URL.getValue(), PHISHING_URL.getLabel()),
                createDictItem(FAKE_LOAN_URL.getValue(), FAKE_LOAN_URL.getLabel()),
                createDictItem(IMPERSONATION_CUSTOMER_SERVICE_URL.getValue(), IMPERSONATION_CUSTOMER_SERVICE_URL.getLabel()),
                createDictItem(FAKE_CREDIT_REPORT_URL.getValue(), FAKE_CREDIT_REPORT_URL.getLabel()),
                createDictItem(GAME_ITEM_FRAUD_URL.getValue(), GAME_ITEM_FRAUD_URL.getLabel()),
                createDictItem(BRUSH_ORDER_URL.getValue(), BRUSH_ORDER_URL.getLabel()),
                createDictItem(FAKE_LAW_ENFORCEMENT_MASTER_URL.getValue(), FAKE_LAW_ENFORCEMENT_MASTER_URL.getLabel()),
                createDictItem(MOBILE_TROJAN_MASTER_URL.getValue(), MOBILE_TROJAN_MASTER_URL.getLabel()),
                createDictItem(MONEY_LAUNDERING_URL.getValue(), MONEY_LAUNDERING_URL.getLabel()),
                createDictItem(NUDE_CHAT_BACKEND_URL.getValue(), NUDE_CHAT_BACKEND_URL.getLabel()),
                createDictItem(SCREEN_SHARING_DOWNLOAD_URL.getValue(), SCREEN_SHARING_DOWNLOAD_URL.getLabel()),
                createDictItem(FRAUD_APP_DOWNLOAD_URL.getValue(), FRAUD_APP_DOWNLOAD_URL.getLabel()),
                createDictItem(FRAUD_APP_MASTER_URL.getValue(), FRAUD_APP_MASTER_URL.getLabel()),
                createDictItem(SCREEN_SHARING_MASTER_URL.getValue(), SCREEN_SHARING_MASTER_URL.getLabel()),
                createDictItem(HIGH_RISK_PROXY_URL.getValue(), HIGH_RISK_PROXY_URL.getLabel()),
                createDictItem(HIGH_RISK_CHAT_APP_URL.getValue(), HIGH_RISK_CHAT_APP_URL.getLabel())
        ));

        // 区县字典
        dictData.put("baseCoutryType", Arrays.asList(
                createDictItem(XINZHOU_DISTRICT.getValue(), XINZHOU_DISTRICT.getLabel()),
                createDictItem(GUANGXIN_DISTRICT.getValue(), GUANGXIN_DISTRICT.getLabel()),
                createDictItem(GUANGFENG_DISTRICT.getValue(), GUANGFENG_DISTRICT.getLabel()),
                createDictItem(YANSHAN_COUNTY.getValue(), YANSHAN_COUNTY.getLabel()),
                createDictItem(YUSHAN_COUNTY.getValue(), YUSHAN_COUNTY.getLabel()),
                createDictItem(DEXING_CITY.getValue(), DEXING_CITY.getLabel()),
                createDictItem(HENGFENG_COUNTY.getValue(), HENGFENG_COUNTY.getLabel()),
                createDictItem(YIYANG_COUNTY.getValue(), YIYANG_COUNTY.getLabel()),
                createDictItem(WUYUAN_COUNTY.getValue(), WUYUAN_COUNTY.getLabel()),
                createDictItem(WANNIAN_COUNTY.getValue(), WANNIAN_COUNTY.getLabel()),
                createDictItem(POYANG_COUNTY.getValue(), POYANG_COUNTY.getLabel()),
                createDictItem(YUGAN_COUNTY.getValue(), YUGAN_COUNTY.getLabel()),
                createDictItem(SANQINGSHAN_SCENIC_AREA.getValue(), SANQINGSHAN_SCENIC_AREA.getLabel()),
                createDictItem(SHANGRAO_ECONOMIC_DEVELOPMENT_ZONE.getValue(), SHANGRAO_ECONOMIC_DEVELOPMENT_ZONE.getLabel())
        ));

        return AjaxResult.success(dictData);
    }

    /**
     * 创建字典项
     */
    private Map<String, Object> createDictItem(Object value, String label) {
        Map<String, Object> item = new HashMap<>();
        item.put(VALUE, value);
        item.put(LABEL, label);
        return item;
    }

    /**
     * 获取应用名称类型字典数据
     */
    @GetMapping("/appNameTypes")
    public AjaxResult getAppNameTypes() {
        List<Map<String, Object>> dictData = new ArrayList<>();

        for (AppNameType type : AppNameType.values()) {
            Map<String, Object> item = new HashMap<>();
            item.put(VALUE, type.getValue());
            item.put(LABEL, type.getLabel());
            dictData.add(item);
        }
        return AjaxResult.success(dictData);
    }

    /**
     * 获取区县类型字典数据
     */
    @GetMapping("/baseCoutryTypes")
    public AjaxResult getBaseCoutryTypes() {
        List<Map<String, Object>> dictData = new ArrayList<>();

        for (BaseCoutryType type : BaseCoutryType.values()) {
            Map<String, Object> item = new HashMap<>();
            item.put(VALUE, type.getValue());
            item.put(LABEL, type.getLabel());
            dictData.add(item);
        }
        return AjaxResult.success(dictData);
    }
}
