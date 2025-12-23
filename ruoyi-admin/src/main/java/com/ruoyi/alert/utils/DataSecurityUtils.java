package com.ruoyi.alert.utils;

import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.domain.SysOperLog;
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
     * 净化单个SysUser对象（处理自身及关联对象的字符串字段）
     */
    public static SysUser sanitizeSysUser(SysUser user) {
        if (user == null) return null;

        // 1. 处理SysUser自身的字符串字段（防XSS+脱敏）
        // 用户账号
        if (user.getUserName() != null) {
            user.setUserName(DataSecurityUtils.escapeHtml(user.getUserName()));
        }
        // 用户昵称（用户输入，高风险XSS字段）
        if (user.getNickName() != null) {
            user.setNickName(DataSecurityUtils.escapeHtml(user.getNickName()));
        }
//        // 邮箱（敏感信息，脱敏+转义）
//        if (user.getEmail() != null) {
//            String maskedEmail = DataSecurityUtils.maskEmail(user.getEmail());
//            user.setEmail(DataSecurityUtils.escapeHtml(maskedEmail));
//        }
//        // 手机号码（敏感信息，脱敏+转义）
//        if (user.getPhonenumber() != null) {
//            String maskedPhone = DataSecurityUtils.maskPhone(user.getPhonenumber());
//            user.setPhonenumber(DataSecurityUtils.escapeHtml(maskedPhone));
//        }
        // 用户性别（字符串类型，转义）
        if (user.getSex() != null) {
            user.setSex(DataSecurityUtils.escapeHtml(user.getSex()));
        }
        // 用户头像（路径字段，防XSS）
        if (user.getAvatar() != null) {
            user.setAvatar(DataSecurityUtils.escapeHtml(user.getAvatar()));
        }
        // 账号状态（字符串类型，转义）
        if (user.getStatus() != null) {
            user.setStatus(DataSecurityUtils.escapeHtml(user.getStatus()));
        }
        // 删除标志（字符串类型，转义）
        if (user.getDelFlag() != null) {
            user.setDelFlag(DataSecurityUtils.escapeHtml(user.getDelFlag()));
        }
        // 最后登录IP（可能包含特殊字符，转义）
        if (user.getLoginIp() != null) {
            user.setLoginIp(DataSecurityUtils.escapeHtml(user.getLoginIp()));
        }
        // 处理关联对象:角色列表
        user.setRoles(DataSecurityUtils.sanitizeRoleList(user.getRoles()));

        // 处理父类BaseEntity中的字符串字段
        if (user.getCreateBy() != null) {
            user.setCreateBy(DataSecurityUtils.escapeHtml(user.getCreateBy()));
        }
        if (user.getUpdateBy() != null) {
            user.setUpdateBy(DataSecurityUtils.escapeHtml(user.getUpdateBy()));
        }
        if (user.getRemark() != null) {
            user.setRemark(DataSecurityUtils.escapeHtml(user.getRemark()));
        }

        return user;
    }

    /**
     * 净化SysUser列表（批量处理）
     */
    public static List<SysUser> sanitizeSysUserList(List<SysUser> userList) {
        if (userList == null || userList.isEmpty()) return userList;
        for (int i = 0; i < userList.size(); i++) {
            userList.set(i, sanitizeSysUser(userList.get(i)));
        }
        return userList;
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
     * 净化SysOperLog列表，对所有字符串字段进行HTML转义（防XSS）
     */
    public static List<SysOperLog> sanitizeOperLogList(List<SysOperLog> operLogList) {
        if (operLogList == null || operLogList.isEmpty()) {
            return operLogList;
        }
        for (SysOperLog operLog : operLogList) {
            // 1. 处理SysOperLog自身的字符串字段
            // 操作模块（高风险，可能包含用户输入）
            if (operLog.getTitle() != null) {
                operLog.setTitle(DataSecurityUtils.escapeHtml(operLog.getTitle()));
            }
            // 请求方法（类名+方法名，需防异常字符）
            if (operLog.getMethod() != null) {
                operLog.setMethod(DataSecurityUtils.escapeHtml(operLog.getMethod()));
            }
            // 请求方式（GET/POST等，转义确保安全）
            if (operLog.getRequestMethod() != null) {
                operLog.setRequestMethod(DataSecurityUtils.escapeHtml(operLog.getRequestMethod()));
            }
            // 操作人员（用户名，需转义）
            if (operLog.getOperName() != null) {
                operLog.setOperName(DataSecurityUtils.escapeHtml(operLog.getOperName()));
            }
            // 部门名称（需转义）
            if (operLog.getDeptName() != null) {
                operLog.setDeptName(DataSecurityUtils.escapeHtml(operLog.getDeptName()));
            }
            // 请求URL（可能包含特殊字符，转义）
            if (operLog.getOperUrl() != null) {
                operLog.setOperUrl(DataSecurityUtils.escapeHtml(operLog.getOperUrl()));
            }
            // 操作IP（需转义）
            if (operLog.getOperIp() != null) {
                operLog.setOperIp(DataSecurityUtils.escapeHtml(operLog.getOperIp()));
            }
            // 操作地点（可能包含特殊字符，转义）
            if (operLog.getOperLocation() != null) {
                operLog.setOperLocation(DataSecurityUtils.escapeHtml(operLog.getOperLocation()));
            }
            // 请求参数（高风险，可能包含用户输入的任意内容）
            if (operLog.getOperParam() != null) {
                operLog.setOperParam(DataSecurityUtils.escapeHtml(operLog.getOperParam()));
            }
            // 返回参数（高风险，可能包含系统输出的敏感字符）
            if (operLog.getJsonResult() != null) {
                operLog.setJsonResult(DataSecurityUtils.escapeHtml(operLog.getJsonResult()));
            }
            // 错误消息（可能包含异常堆栈信息，需转义）
            if (operLog.getErrorMsg() != null) {
                operLog.setErrorMsg(DataSecurityUtils.escapeHtml(operLog.getErrorMsg()));
            }

            // 2. 处理父类BaseEntity中的字符串字段
            if (operLog.getCreateBy() != null) {
                operLog.setCreateBy(DataSecurityUtils.escapeHtml(operLog.getCreateBy()));
            }
            if (operLog.getUpdateBy() != null) {
                operLog.setUpdateBy(DataSecurityUtils.escapeHtml(operLog.getUpdateBy()));
            }
            if (operLog.getRemark() != null) { // 若BaseEntity包含remark字段
                operLog.setRemark(DataSecurityUtils.escapeHtml(operLog.getRemark()));
            }
        }
        return operLogList;
    }

    /**
     * 净化SysConfig列表，对所有字符串字段进行HTML转义（防XSS）
     */
    public static List<SysConfig> sanitizeConfigList(List<SysConfig> configList) {
        if (configList == null || configList.isEmpty()) {
            return configList;
        }
        for (SysConfig config : configList) {
            // 1. 处理SysConfig自身的字符串字段
            // 参数名称（用户可见，高风险XSS字段）
            if (config.getConfigName() != null) {
                config.setConfigName(DataSecurityUtils.escapeHtml(config.getConfigName()));
            }
            // 参数键名（可能用于前端展示或配置，需转义）
            if (config.getConfigKey() != null) {
                config.setConfigKey(DataSecurityUtils.escapeHtml(config.getConfigKey()));
            }
            // 参数键值（高风险，可能包含用户输入的配置内容）
            if (config.getConfigValue() != null) {
                config.setConfigValue(DataSecurityUtils.escapeHtml(config.getConfigValue()));
            }
            // 系统内置标识（字符串类型，需转义）
            if (config.getConfigType() != null) {
                config.setConfigType(DataSecurityUtils.escapeHtml(config.getConfigType()));
            }

            // 2. 处理父类BaseEntity中的字符串字段
            if (config.getCreateBy() != null) {
                config.setCreateBy(DataSecurityUtils.escapeHtml(config.getCreateBy()));
            }
            if (config.getUpdateBy() != null) {
                config.setUpdateBy(DataSecurityUtils.escapeHtml(config.getUpdateBy()));
            }
            if (config.getRemark() != null) { // 若BaseEntity包含remark字段
                config.setRemark(DataSecurityUtils.escapeHtml(config.getRemark()));
            }
        }
        return configList;
    }
}