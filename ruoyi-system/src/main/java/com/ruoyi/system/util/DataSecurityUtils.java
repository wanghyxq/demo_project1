package com.ruoyi.system.util;

import com.ruoyi.common.core.domain.entity.*;
import com.ruoyi.system.domain.SysLogininfor;
import com.ruoyi.system.domain.SysPost;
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
     * 净化部门列表：对所有字符串字段进行HTML转义
     */
    public static List<SysDept> sanitizeDeptList(List<SysDept> deptList) {
        if (deptList == null || deptList.isEmpty()) {
            return deptList;
        }
        for (SysDept dept : deptList) {
            // 1. 处理部门自身字符串字段
            // 部门名称（高风险，用于TreeSelect的label）
            dept.setDeptName(DataSecurityUtils.escapeHtml(dept.getDeptName()));
            // 祖级列表
            dept.setAncestors(DataSecurityUtils.escapeHtml(dept.getAncestors()));
            // 负责人
            dept.setLeader(DataSecurityUtils.escapeHtml(dept.getLeader()));
            // 联系电话
            dept.setPhone(DataSecurityUtils.escapeHtml(dept.getPhone()));
            // 邮箱
            dept.setEmail(DataSecurityUtils.escapeHtml(dept.getEmail()));
            // 部门状态
            dept.setStatus(DataSecurityUtils.escapeHtml(dept.getStatus()));
            // 删除标志
            dept.setDelFlag(DataSecurityUtils.escapeHtml(dept.getDelFlag()));
            // 父部门名称
            dept.setParentName(DataSecurityUtils.escapeHtml(dept.getParentName()));

            // 2. 处理父类BaseEntity的字符串字段
            dept.setCreateBy(DataSecurityUtils.escapeHtml(dept.getCreateBy()));
            dept.setUpdateBy(DataSecurityUtils.escapeHtml(dept.getUpdateBy()));
            dept.setRemark(DataSecurityUtils.escapeHtml(dept.getRemark()));
        }
        return deptList;
    }

    /**
     * 净化SysRole列表，对所有字符串字段和字符串集合进行HTML转义（防XSS）
     */
    public static List<SysRole> sanitizeRoleList(List<SysRole> roleList) {
        if (roleList == null || roleList.isEmpty()) {
            return roleList;
        }
        for (SysRole role : roleList) {
            // 1. 处理SysRole自身的字符串字段
            // 角色名称
            if (role.getRoleName() != null) {
                role.setRoleName(HtmlUtils.htmlEscape(role.getRoleName()));
            }
            // 角色权限标识
            if (role.getRoleKey() != null) {
                role.setRoleKey(HtmlUtils.htmlEscape(role.getRoleKey()));
            }
            // 数据范围
            if (role.getDataScope() != null) {
                role.setDataScope(HtmlUtils.htmlEscape(role.getDataScope()));
            }
            // 角色状态
            if (role.getStatus() != null) {
                role.setStatus(HtmlUtils.htmlEscape(role.getStatus()));
            }
            // 删除标志
            if (role.getDelFlag() != null) {
                role.setDelFlag(HtmlUtils.htmlEscape(role.getDelFlag()));
            }

            // 2. 处理角色权限集合
            Set<String> permissions = role.getPermissions();
            if (permissions != null && !permissions.isEmpty()) {
                Set<String> sanitizedPermissions = new HashSet<>();
                for (String perm : permissions) {
                    sanitizedPermissions.add(HtmlUtils.htmlEscape(perm));
                }
                role.setPermissions(sanitizedPermissions);
            }

            if (role.getCreateBy() != null) {
                role.setCreateBy(HtmlUtils.htmlEscape(role.getCreateBy()));
            }
            if (role.getUpdateBy() != null) {
                role.setUpdateBy(HtmlUtils.htmlEscape(role.getUpdateBy()));
            }
            if (role.getRemark() != null) {
                role.setRemark(HtmlUtils.htmlEscape(role.getRemark()));
            }
        }
        return roleList;
    }

    /**
     * 净化单个SysMenu对象（处理所有字符串字段及子菜单）
     * @param menu 待净化的菜单对象
     * @return 净化后的菜单对象
     */
    public static SysMenu sanitizeSysMenu(SysMenu menu) {
        if (menu == null) {
            return null;
        }

        // 1. 处理自身字符串字段（HTML转义）
        // 菜单名称（高风险，前端直接展示）
        menu.setMenuName(escapeHtml(menu.getMenuName()));
        // 父菜单名称
        menu.setParentName(escapeHtml(menu.getParentName()));
        // 路由地址（可能包含特殊字符）
        menu.setPath(escapeHtml(menu.getPath()));
        // 组件路径
        menu.setComponent(escapeHtml(menu.getComponent()));
        // 路由参数（可能包含用户输入的参数）
        menu.setQuery(escapeHtml(menu.getQuery()));
        // 路由名称
        menu.setRouteName(escapeHtml(menu.getRouteName()));
        // 是否为外链（字符串标识）
        menu.setIsFrame(escapeHtml(menu.getIsFrame()));
        // 是否缓存（字符串标识）
        menu.setIsCache(escapeHtml(menu.getIsCache()));
        // 菜单类型（M/C/F）
        menu.setMenuType(escapeHtml(menu.getMenuType()));
        // 显示状态
        menu.setVisible(escapeHtml(menu.getVisible()));
        // 菜单状态
        menu.setStatus(escapeHtml(menu.getStatus()));
        // 权限字符串
        menu.setPerms(escapeHtml(menu.getPerms()));
        // 菜单图标（可能包含样式类名）
        menu.setIcon(escapeHtml(menu.getIcon()));

        // 2. 处理父类BaseEntity中的字符串字段（如创建人、更新人、备注等）
        menu.setCreateBy(escapeHtml(menu.getCreateBy()));
        menu.setUpdateBy(escapeHtml(menu.getUpdateBy()));
        menu.setRemark(escapeHtml(menu.getRemark()));

        // 3. 递归处理子菜单（确保子菜单的所有字段也被净化）
        List<SysMenu> children = menu.getChildren();
        if (children != null && !children.isEmpty()) {
            for (int i = 0; i < children.size(); i++) {
                children.set(i, sanitizeSysMenu(children.get(i)));
            }
            menu.setChildren(children);
        }

        return menu;
    }

    /**
     * 净化SysMenu列表（批量处理）
     * @param menuList 待净化的菜单列表
     * @return 净化后的菜单列表
     */
    public static List<SysMenu> sanitizeSysMenuList(List<SysMenu> menuList) {
        if (menuList == null || menuList.isEmpty()) {
            return menuList;
        }
        for (int i = 0; i < menuList.size(); i++) {
            menuList.set(i, sanitizeSysMenu(menuList.get(i)));
        }
        return menuList;
    }

    /**
     * 净化SysPost列表，对所有字符串字段进行HTML转义（防XSS）
     */
    public static List<SysPost> sanitizePostList(List<SysPost> postList) {
        if (postList == null || postList.isEmpty()) {
            return postList;
        }
        for (SysPost post : postList) {
            // 1. 处理SysPost自身的字符串字段
            // 岗位编码（可能包含特殊字符，需转义）
            if (post.getPostCode() != null) {
                post.setPostCode(DataSecurityUtils.escapeHtml(post.getPostCode()));
            }
            // 岗位名称（用户可见，高风险XSS字段，必须转义）
            if (post.getPostName() != null) {
                post.setPostName(DataSecurityUtils.escapeHtml(post.getPostName()));
            }
            // 岗位状态（字符串类型，需转义）
            if (post.getStatus() != null) {
                post.setStatus(DataSecurityUtils.escapeHtml(post.getStatus()));
            }
            if (post.getCreateBy() != null) {
                post.setCreateBy(DataSecurityUtils.escapeHtml(post.getCreateBy()));
            }
            if (post.getUpdateBy() != null) {
                post.setUpdateBy(DataSecurityUtils.escapeHtml(post.getUpdateBy()));
            }
            if (post.getRemark() != null) { // 若BaseEntity包含remark字段
                post.setRemark(DataSecurityUtils.escapeHtml(post.getRemark()));
            }
        }
        return postList;
    }

    /**
     * 净化单个SysLogininfor对象（处理所有字符串字段）
     * @param logininfor 待净化的登录日志对象
     * @return 净化后的登录日志对象
     */
    public static SysLogininfor sanitizeSysLogininfor(SysLogininfor logininfor) {
        if (logininfor == null) {
            return null;
        }

        // 1. 处理自身字符串字段（HTML转义）
        // 用户账号（前端展示，需防XSS）
        logininfor.setUserName(escapeHtml(logininfor.getUserName()));
        // 登录状态（字符串标识，如"0"成功/"1"失败）
        logininfor.setStatus(escapeHtml(logininfor.getStatus()));
        // 登录IP地址（可能包含特殊字符，如IPv6的冒号）
        logininfor.setIpaddr(escapeHtml(logininfor.getIpaddr()));
        // 登录地点（可能包含特殊字符，如城市名中的符号）
        logininfor.setLoginLocation(escapeHtml(logininfor.getLoginLocation()));
        // 浏览器类型（可能包含版本号等特殊字符）
        logininfor.setBrowser(escapeHtml(logininfor.getBrowser()));
        // 操作系统（可能包含特殊字符）
        logininfor.setOs(escapeHtml(logininfor.getOs()));
        // 提示消息（高风险，可能包含错误信息或用户输入内容）
        logininfor.setMsg(escapeHtml(logininfor.getMsg()));

        // 2. 处理父类BaseEntity中的字符串字段（如创建人、更新人、备注等）
        logininfor.setCreateBy(escapeHtml(logininfor.getCreateBy()));
        logininfor.setUpdateBy(escapeHtml(logininfor.getUpdateBy()));
        logininfor.setRemark(escapeHtml(logininfor.getRemark()));

        return logininfor;
    }

    /**
     * 净化SysLogininfor列表（批量处理）
     * @param logininforList 待净化的登录日志列表
     * @return 净化后的登录日志列表
     */
    public static List<SysLogininfor> sanitizeSysLogininforList(List<SysLogininfor> logininforList) {
        if (logininforList == null || logininforList.isEmpty()) {
            return logininforList;
        }
        for (int i = 0; i < logininforList.size(); i++) {
            logininforList.set(i, sanitizeSysLogininfor(logininforList.get(i)));
        }
        return logininforList;
    }

    /**
     * 净化单个SysDictData对象（处理所有字符串字段）
     * @param dictData 待净化的字典数据对象
     * @return 净化后的字典数据对象
     */
    public static SysDictData sanitizeSysDictData(SysDictData dictData) {
        if (dictData == null) {
            return null;
        }

        // 1. 处理自身字符串字段（HTML转义）
        // 字典标签（前端直接展示，高风险XSS字段）
        dictData.setDictLabel(escapeHtml(dictData.getDictLabel()));
        // 字典键值（可能用于前端渲染或逻辑判断）
        dictData.setDictValue(escapeHtml(dictData.getDictValue()));
        // 字典类型（关联字典分类，需转义）
        dictData.setDictType(escapeHtml(dictData.getDictType()));
        // 样式属性（可能包含CSS类名或样式，需转义）
        dictData.setCssClass(escapeHtml(dictData.getCssClass()));
        // 表格字典样式（可能包含前端样式定义）
        dictData.setListClass(escapeHtml(dictData.getListClass()));
        // 是否默认（字符串标识：Y/N）
        dictData.setIsDefault(escapeHtml(dictData.getIsDefault()));
        // 状态（0正常/1停用，字符串类型）
        dictData.setStatus(escapeHtml(dictData.getStatus()));

        // 2. 处理父类BaseEntity中的字符串字段（如创建人、更新人、备注等）
        dictData.setCreateBy(escapeHtml(dictData.getCreateBy()));
        dictData.setUpdateBy(escapeHtml(dictData.getUpdateBy()));
        dictData.setRemark(escapeHtml(dictData.getRemark()));

        return dictData;
    }

    /**
     * 净化SysDictData列表（批量处理）
     * @param dictDataList 待净化的字典数据列表
     * @return 净化后的字典数据列表
     */
    public static List<SysDictData> sanitizeSysDictDataList(List<SysDictData> dictDataList) {
        if (dictDataList == null || dictDataList.isEmpty()) {
            return dictDataList;
        }
        for (int i = 0; i < dictDataList.size(); i++) {
            dictDataList.set(i, sanitizeSysDictData(dictDataList.get(i)));
        }
        return dictDataList;
    }

}