package com.ruoyi.alert.common.enums;

/**
 * 网址大类枚举类
 */
public enum AppNameType {
    FAKE_INVESTMENT_APP(1, "虚假投资APP"),
    FAKE_GAMBLING_APP(2, "虚假赌博APP"),
    FAKE_LOAN_APP(3, "虚假贷款APP"),
    FAKE_LAW_ENFORCEMENT_APP(4, "仿冒公检法APP"),
    BRUSH_ORDER_APP(5, "网络刷单APP"),
    MOBILE_TROJAN_APP(6, "手机木马APP"),
    NUDE_CHAT_SCAM_APP(7, "裸聊诈骗APP"),
    COUNTERFEIT_APP(8, "山寨仿冒APP"),
    SCREEN_SHARING_SCAM_APP(9, "共享屏幕诈骗APP"),
    FAKE_INVESTMENT_URL(10, "虚假投资诈骗网址"),
    FAKE_GAMBLING_URL(11, "虚假赌博诈骗网址"),
    SHOPPING_REFUND_URL(12, "购物退款诈骗网址"),
    LOTTERY_SCAM_URL(13, "中奖诈骗网址"),
    PHISHING_URL(14, "钓鱼仿冒网址"),
    FAKE_LOAN_URL(15, "虚假贷款网址"),
    IMPERSONATION_CUSTOMER_SERVICE_URL(16, "冒充客服诈骗网址"),
    FAKE_CREDIT_REPORT_URL(17, "虚假征信诈骗网址"),
    GAME_ITEM_FRAUD_URL(18, "网游道具虚假交易网址"),
    BRUSH_ORDER_URL(19, "网络刷单网址"),
    FAKE_LAW_ENFORCEMENT_MASTER_URL(20, "仿冒公检法主控网址"),
    MOBILE_TROJAN_MASTER_URL(21, "手机木马主控网址"),
    MONEY_LAUNDERING_URL(22, "跑分诈骗网址"),
    NUDE_CHAT_BACKEND_URL(23, "裸聊诈骗后台网址"),
    SCREEN_SHARING_DOWNLOAD_URL(24, "共享屏幕APP加密下载网址"),
    FRAUD_APP_DOWNLOAD_URL(25, "涉诈APP加密下载网址"),
    FRAUD_APP_MASTER_URL(26, "涉诈APP主控网址"),
    SCREEN_SHARING_MASTER_URL(27, "共享屏幕主控网址"),
    HIGH_RISK_PROXY_URL(28, "高危动态代理网址"),
    HIGH_RISK_CHAT_APP_URL(29, "高危聊天APP主控网址");

    private final Integer value;
    private final String label;

    AppNameType(Integer value, String label) {
        this.value = value;
        this.label = label;
    }

    public Integer getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 根据值获取枚举
     */
    public static AppNameType getByValue(Integer value) {
        for (AppNameType type : AppNameType.values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据标签获取枚举
     */
    public static AppNameType getByLabel(String label) {
        for (AppNameType type : AppNameType.values()) {
            if (type.getLabel().equals(label)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 获取所有枚举值
     */
    public static AppNameType[] getAll() {
        return AppNameType.values();
    }
}