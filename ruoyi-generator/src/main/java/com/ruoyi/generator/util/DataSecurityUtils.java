package com.ruoyi.generator.util;

import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.generator.domain.GenTable;
import com.ruoyi.generator.domain.GenTableColumn;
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
     * 身份证号脱敏：保留前6位和后4位，中间用*代替
     */
    public static String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() != 18) {
            return idCard;
        }
        return idCard.substring(0, 6) + "**********" + idCard.substring(14);
    }

    /**
     * 手机号脱敏：保留前3位和后4位，中间用*代替
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 净化单个GenTable对象（处理自身及关联对象的字符串字段）
     */
    public static GenTable sanitizeGenTable(GenTable genTable) {
        if (genTable == null) {
            return null;
        }

        // 处理GenTable自身的字符串字段
        // 表名称、表描述等核心字段
        if (genTable.getTableName() != null) {
            genTable.setTableName(HtmlUtils.htmlEscape(genTable.getTableName()));
        }
        if (genTable.getTableComment() != null) {
            genTable.setTableComment(HtmlUtils.htmlEscape(genTable.getTableComment()));
        }
        // 关联父表相关字段
        if (genTable.getSubTableName() != null) {
            genTable.setSubTableName(HtmlUtils.htmlEscape(genTable.getSubTableName()));
        }
        if (genTable.getSubTableFkName() != null) {
            genTable.setSubTableFkName(HtmlUtils.htmlEscape(genTable.getSubTableFkName()));
        }
        // 实体类及代码生成相关字段
        if (genTable.getClassName() != null) {
            genTable.setClassName(HtmlUtils.htmlEscape(genTable.getClassName()));
        }
        if (genTable.getTplCategory() != null) {
            genTable.setTplCategory(HtmlUtils.htmlEscape(genTable.getTplCategory()));
        }
        if (genTable.getTplWebType() != null) {
            genTable.setTplWebType(HtmlUtils.htmlEscape(genTable.getTplWebType()));
        }
        if (genTable.getPackageName() != null) {
            genTable.setPackageName(HtmlUtils.htmlEscape(genTable.getPackageName()));
        }
        if (genTable.getModuleName() != null) {
            genTable.setModuleName(HtmlUtils.htmlEscape(genTable.getModuleName()));
        }
        if (genTable.getBusinessName() != null) {
            genTable.setBusinessName(HtmlUtils.htmlEscape(genTable.getBusinessName()));
        }
        if (genTable.getFunctionName() != null) {
            genTable.setFunctionName(HtmlUtils.htmlEscape(genTable.getFunctionName()));
        }
        if (genTable.getFunctionAuthor() != null) {
            genTable.setFunctionAuthor(HtmlUtils.htmlEscape(genTable.getFunctionAuthor()));
        }
        if (genTable.getGenType() != null) {
            genTable.setGenType(HtmlUtils.htmlEscape(genTable.getGenType()));
        }
        if (genTable.getGenPath() != null) {
            genTable.setGenPath(HtmlUtils.htmlEscape(genTable.getGenPath()));
        }
        // 其他配置字段
        if (genTable.getOptions() != null) {
            genTable.setOptions(HtmlUtils.htmlEscape(genTable.getOptions()));
        }
        if (genTable.getTreeCode() != null) {
            genTable.setTreeCode(HtmlUtils.htmlEscape(genTable.getTreeCode()));
        }
        if (genTable.getTreeParentCode() != null) {
            genTable.setTreeParentCode(HtmlUtils.htmlEscape(genTable.getTreeParentCode()));
        }
        if (genTable.getTreeName() != null) {
            genTable.setTreeName(HtmlUtils.htmlEscape(genTable.getTreeName()));
        }
        if (genTable.getParentMenuName() != null) {
            genTable.setParentMenuName(HtmlUtils.htmlEscape(genTable.getParentMenuName()));
        }

        // 2. 处理关联的主键字段（GenTableColumn类型）
        genTable.setPkColumn(sanitizeGenTableColumn(genTable.getPkColumn()));

        // 3. 处理子表（递归净化，因为subTable也是GenTable类型）
        genTable.setSubTable(sanitizeGenTable(genTable.getSubTable()));

        // 4. 处理表列信息列表（List<GenTableColumn>）
        genTable.setColumns(sanitizeGenTableColumnList(genTable.getColumns()));

        // 5. 处理父类BaseEntity中的字符串字段（如创建人、更新人、备注等）
        if (genTable.getCreateBy() != null) {
            genTable.setCreateBy(HtmlUtils.htmlEscape(genTable.getCreateBy()));
        }
        if (genTable.getUpdateBy() != null) {
            genTable.setUpdateBy(HtmlUtils.htmlEscape(genTable.getUpdateBy()));
        }
        if (genTable.getRemark() != null) { // 若BaseEntity有remark字段
            genTable.setRemark(HtmlUtils.htmlEscape(genTable.getRemark()));
        }

        return genTable;
    }

    /**
     * 净化GenTable列表（批量处理）
     */
    public static List<GenTable> sanitizeGenTableList(List<GenTable> genTableList) {
        if (genTableList == null || genTableList.isEmpty()) {
            return genTableList;
        }
        for (int i = 0; i < genTableList.size(); i++) {
            genTableList.set(i, sanitizeGenTable(genTableList.get(i)));
        }
        return genTableList;
    }

    /**
     * 净化单个GenTableColumn对象，对所有字符串字段进行HTML转义（防XSS）
     */
    public static GenTableColumn sanitizeGenTableColumn(GenTableColumn column) {
        if (column == null) {
            return null;
        }
        // 1. 处理自身字符串字段
        // 列名称
        if (column.getColumnName() != null) {
            column.setColumnName(HtmlUtils.htmlEscape(column.getColumnName()));
        }
        // 列描述
        if (column.getColumnComment() != null) {
            column.setColumnComment(HtmlUtils.htmlEscape(column.getColumnComment()));
        }
        // 列类型
        if (column.getColumnType() != null) {
            column.setColumnType(HtmlUtils.htmlEscape(column.getColumnType()));
        }
        // JAVA类型（如String、Integer等，转义确保安全）
        if (column.getJavaType() != null) {
            column.setJavaType(HtmlUtils.htmlEscape(column.getJavaType()));
        }
        // JAVA字段名
        if (column.getJavaField() != null) {
            column.setJavaField(HtmlUtils.htmlEscape(column.getJavaField()));
        }
        // 主键标识
        if (column.getIsPk() != null) {
            column.setIsPk(HtmlUtils.htmlEscape(column.getIsPk()));
        }
        // 自增标识（1是/0否）
        if (column.getIsIncrement() != null) {
            column.setIsIncrement(HtmlUtils.htmlEscape(column.getIsIncrement()));
        }
        // 必填标识（1是/0否）
        if (column.getIsRequired() != null) {
            column.setIsRequired(HtmlUtils.htmlEscape(column.getIsRequired()));
        }
        // 插入字段标识（1是/0否）
        if (column.getIsInsert() != null) {
            column.setIsInsert(HtmlUtils.htmlEscape(column.getIsInsert()));
        }
        // 编辑字段标识（1是/0否）
        if (column.getIsEdit() != null) {
            column.setIsEdit(HtmlUtils.htmlEscape(column.getIsEdit()));
        }
        // 列表字段标识（1是/0否）
        if (column.getIsList() != null) {
            column.setIsList(HtmlUtils.htmlEscape(column.getIsList()));
        }
        // 查询字段标识（1是/0否）
        if (column.getIsQuery() != null) {
            column.setIsQuery(HtmlUtils.htmlEscape(column.getIsQuery()));
        }
        // 查询方式
        if (column.getQueryType() != null) {
            column.setQueryType(HtmlUtils.htmlEscape(column.getQueryType()));
        }
        // 显示类型
        if (column.getHtmlType() != null) {
            column.setHtmlType(HtmlUtils.htmlEscape(column.getHtmlType()));
        }
        // 字典类型
        if (column.getDictType() != null) {
            column.setDictType(HtmlUtils.htmlEscape(column.getDictType()));
        }
        if (column.getCreateBy() != null) {
            column.setCreateBy(HtmlUtils.htmlEscape(column.getCreateBy()));
        }
        if (column.getUpdateBy() != null) {
            column.setUpdateBy(HtmlUtils.htmlEscape(column.getUpdateBy()));
        }
        if (column.getRemark() != null) {
            column.setRemark(HtmlUtils.htmlEscape(column.getRemark()));
        }
        return column;
    }

    /**
     * 净化GenTableColumn列表（防XSS）
     */
    public static List<GenTableColumn> sanitizeGenTableColumnList(List<GenTableColumn> columns) {
        if (columns == null || columns.isEmpty()) {
            return columns;
        }
        // 遍历列表，对每个对象进行净化
        for (int i = 0; i < columns.size(); i++) {
            columns.set(i, sanitizeGenTableColumn(columns.get(i)));
        }
        return columns;
    }
}