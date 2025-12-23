package com.ruoyi.alert.utils;

import com.ruoyi.alert.common.enums.BaseCoutryType;

public class BaseCountryConverterUtils {

    /**
     * 将base_country字符串转换为dept_id整数值
     * @param baseCountry 区域字符串（如："信州区"）
     * @return 对应的数字ID，如果找不到返回null
     */
    public static Integer convertToDeptId(String baseCountry) {
        if (baseCountry == null || baseCountry.trim().isEmpty()) {
            return null;
        }
        return BaseCoutryType.getValueByLabel(baseCountry.trim());
    }

    /**
     * 将dept_id整数值转换为base_country字符串
     * @param deptId 区域数字ID
     * @return 对应的区域字符串，如果找不到返回null
     */
    public static String convertToBaseCountry(Integer deptId) {
        if (deptId == null) {
            return null;
        }
        return BaseCoutryType.getLabelByValue(deptId);
    }

    /**
     * 批量转换字符串到数字ID
     */
    public static Integer[] convertToDeptIds(String[] baseCountries) {
        if (baseCountries == null) return null;

        Integer[] result = new Integer[baseCountries.length];
        for (int i = 0; i < baseCountries.length; i++) {
            result[i] = convertToDeptId(baseCountries[i]);
        }
        return result;
    }

    /**
     * 检查字符串是否为有效的区域名称
     */
    public static boolean isValidBaseCountry(String baseCountry) {
        return convertToDeptId(baseCountry) != null;
    }
}
