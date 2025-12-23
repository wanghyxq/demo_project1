package com.ruoyi.alert.common.enums;

/**
 * 区县枚举类
 */
public enum BaseCoutryType {
    XINZHOU_DISTRICT(1, "信州区"),
    GUANGXIN_DISTRICT(2, "广信区"),
    GUANGFENG_DISTRICT(3, "广丰区"),
    YANSHAN_COUNTY(4, "铅山县"),
    YUSHAN_COUNTY(5, "玉山县"),
    DEXING_CITY(6, "德兴市"),
    HENGFENG_COUNTY(7, "横峰县"),
    YIYANG_COUNTY(8, "弋阳县"),
    WUYUAN_COUNTY(9, "婺源县"),
    WANNIAN_COUNTY(10, "万年县"),
    POYANG_COUNTY(11, "鄱阳县"),
    YUGAN_COUNTY(12, "余干县"),
    SANQINGSHAN_SCENIC_AREA(13, "三清山风景名胜区"),
    SHANGRAO_ECONOMIC_DEVELOPMENT_ZONE(14, "上饶经济技术开发区");

    private final Integer value;
    private final String label;

    BaseCoutryType(Integer value, String label) {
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
    public static BaseCoutryType getByValue(Integer value) {
        for (BaseCoutryType type : BaseCoutryType.values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据标签获取枚举
     */
    public static BaseCoutryType getByLabel(String label) {
        for (BaseCoutryType type : BaseCoutryType.values()) {
            if (type.getLabel().equals(label)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 获取所有枚举值
     */
    public static BaseCoutryType[] getAll() {
        return BaseCoutryType.values();
    }

    /**
     * 根据数值获取标签
     */
    public static String getLabelByValue(Integer value) {
        BaseCoutryType type = getByValue(value);
        return type != null ? type.getLabel() : null;
    }

    /**
     * 根据标签获取数值
     */
    public static Integer getValueByLabel(String label) {
        BaseCoutryType type = getByLabel(label);
        return type != null ? type.getValue() : null;
    }
}
