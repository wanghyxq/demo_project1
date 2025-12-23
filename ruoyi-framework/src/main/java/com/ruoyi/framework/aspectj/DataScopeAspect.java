package com.ruoyi.framework.aspectj;

import java.util.ArrayList;
import java.util.List;

import com.ruoyi.common.utils.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.framework.security.context.PermissionContextHolder;

/**
 * 数据过滤处理
 *
 * @author ruoyi
 */
@Aspect
@Component
public class DataScopeAspect
{
    /**
     * 全部数据权限
     */
    public static final String DATA_SCOPE_ALL = "1";

    /**
     * 自定数据权限
     */
    public static final String DATA_SCOPE_CUSTOM = "2";

    /**
     * 部门数据权限
     */
    public static final String DATA_SCOPE_DEPT = "3";

    /**
     * 部门及以下数据权限
     */
    public static final String DATA_SCOPE_DEPT_AND_CHILD = "4";

    /**
     * 仅本人数据权限
     */
    public static final String DATA_SCOPE_SELF = "5";

    /**
     * 数据权限过滤关键字
     */
    public static final String DATA_SCOPE = "dataScope";

    @Before("@annotation(controllerDataScope)")
    public void doBefore(JoinPoint point, DataScope controllerDataScope)
    {
        clearDataScope(point);
        handleDataScope(point, controllerDataScope);
    }

    protected void handleDataScope(final JoinPoint joinPoint, DataScope controllerDataScope)
    {
        // 获取当前的用户
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (StringUtils.isNotNull(loginUser))
        {
            SysUser currentUser = loginUser.getUser();
            // 如果是超级管理员，则不过滤数据
            if (StringUtils.isNotNull(currentUser) && !currentUser.isAdmin())
            {
                String permission = StringUtils.defaultIfEmpty(controllerDataScope.permission(), PermissionContextHolder.getContext());
                dataScopeFilter(joinPoint, currentUser, controllerDataScope.deptAlias(), controllerDataScope.userAlias(), permission);
            }
        }
    }

    /**
     * 数据范围过滤
     *
     * @param joinPoint 切点
     * @param user 用户
     * @param deptAlias 部门别名
     * @param userAlias 用户别名
     * @param permission 权限字符
     */
    public static void dataScopeFilter(JoinPoint joinPoint, SysUser user, String deptAlias, String userAlias, String permission)
    {
        StringBuilder sqlString = new StringBuilder();
        List<String> conditions = new ArrayList<>();
        List<String> scopeCustomIds = collectScopeCustomIds(user, permission);

        // 处理所有角色的数据权限
        for (SysRole role : user.getRoles()) {
            // 跳过无效角色或已处理的权限类型
            if (isRoleInvalid(role, conditions, permission)) {
                continue;
            }

            String dataScope = role.getDataScope();
            // 全部权限直接清空现有条件并跳出循环
            if (handleAllDataScope(sqlString, conditions, dataScope)) {
                break;
            }

            // 处理其他权限类型
            appendDataScopeCondition(sqlString, dataScope, role, user, deptAlias, userAlias, scopeCustomIds);
            conditions.add(dataScope);
        }

        // 处理无权限情况
        handleNoPermissionCase(sqlString, conditions, deptAlias);

        // 应用生成的SQL条件
        applySqlCondition(joinPoint, sqlString);
    }

    /**
     * 收集自定义数据权限的角色ID
     */
    private static List<String> collectScopeCustomIds(SysUser user, String permission) {
        List<String> scopeCustomIds = new ArrayList<>();
        user.getRoles().forEach(role -> {
            if (DATA_SCOPE_CUSTOM.equals(role.getDataScope()) &&
                    StringUtils.equals(role.getStatus(), UserConstants.ROLE_NORMAL) &&
                    StringUtils.containsAny(role.getPermissions(), Convert.toStrArray(permission))) {
                scopeCustomIds.add(Convert.toStr(role.getRoleId()));
            }
        });
        return scopeCustomIds;
    }

    /**
     * 判断角色是否无效（禁用或无对应权限）
     */
    private static boolean isRoleInvalid(SysRole role, List<String> conditions, String permission) {
        return conditions.contains(role.getDataScope()) ||
                StringUtils.equals(role.getStatus(), UserConstants.ROLE_DISABLE) ||
                !StringUtils.containsAny(role.getPermissions(), Convert.toStrArray(permission));
    }

    /**
     * 处理全部数据权限
     */
    private static boolean handleAllDataScope(StringBuilder sqlString, List<String> conditions, String dataScope) {
        if (DATA_SCOPE_ALL.equals(dataScope)) {
            sqlString.setLength(0); // 清空现有条件
            conditions.add(dataScope);
            return true;
        }
        return false;
    }

    /**
     * 追加对应的数据权限条件
     */
    private static void appendDataScopeCondition(StringBuilder sqlString, String dataScope, SysRole role,
                                                 SysUser user, String deptAlias, String userAlias,
                                                 List<String> scopeCustomIds) {
        switch (dataScope) {
            case DATA_SCOPE_CUSTOM:
                appendCustomScopeCondition(sqlString, deptAlias, role, scopeCustomIds);
                break;
            case DATA_SCOPE_DEPT:
                sqlString.append(StringUtils.format(" OR {}.dept_id = {} ", deptAlias, user.getDeptId()));
                break;
            case DATA_SCOPE_DEPT_AND_CHILD:
                sqlString.append(StringUtils.format(
                        " OR {}.dept_id IN ( SELECT dept_id FROM sys_dept WHERE dept_id = {} or find_in_set( {} , ancestors ) )",
                        deptAlias, user.getDeptId(), user.getDeptId()));
                break;
            case DATA_SCOPE_SELF:
                appendSelfScopeCondition(sqlString, deptAlias, userAlias, user);
                break;
            default:
                // 处理未定义的数据权限类型，抛出异常便于排查问题
                throw new IllegalArgumentException("未支持的数据权限类型: " + dataScope + "，角色ID: " + role.getRoleId());
        }
    }

    /**
     * 处理自定义数据权限条件
     */
    private static void appendCustomScopeCondition(StringBuilder sqlString, String deptAlias,
                                                   SysRole role, List<String> scopeCustomIds) {
        if (scopeCustomIds.size() > 1) {
            sqlString.append(StringUtils.format(
                    " OR {}.dept_id IN ( SELECT dept_id FROM sys_role_dept WHERE role_id in ({}) ) ",
                    deptAlias, String.join(",", scopeCustomIds)));
        } else {
            sqlString.append(StringUtils.format(
                    " OR {}.dept_id IN ( SELECT dept_id FROM sys_role_dept WHERE role_id = {} ) ",
                    deptAlias, role.getRoleId()));
        }
    }

    /**
     * 处理个人数据权限条件
     */
    private static void appendSelfScopeCondition(StringBuilder sqlString, String deptAlias,
                                                 String userAlias, SysUser user) {
        if (StringUtils.isNotBlank(userAlias)) {
            sqlString.append(StringUtils.format(" OR {}.user_id = {} ", userAlias, user.getUserId()));
        } else {
            // 数据权限为仅本人且没有userAlias别名不查询任何数据
            sqlString.append(StringUtils.format(" OR {}.dept_id = 0 ", deptAlias));
        }
    }

    /**
     * 处理无任何权限的情况
     */
    private static void handleNoPermissionCase(StringBuilder sqlString, List<String> conditions, String deptAlias) {
        if (StringUtils.isEmpty(conditions)) {
            sqlString.append(StringUtils.format(" OR {}.dept_id = 0 ", deptAlias));
        }
    }

    /**
     * 将生成的SQL条件应用到参数中
     */
    private static void applySqlCondition(JoinPoint joinPoint, StringBuilder sqlString) {
        if (StringUtils.isNotBlank(sqlString.toString())) {
            Object params = joinPoint.getArgs()[0];
            if (params instanceof BaseEntity) {
                BaseEntity baseEntity = (BaseEntity) params;
                baseEntity.getParams().put(DATA_SCOPE, " AND (" + sqlString.substring(4) + ")");
            }
        }
    }


    /**
     * 拼接权限sql前先清空params.dataScope参数防止注入
     */
    private void clearDataScope(final JoinPoint joinPoint)
    {
        Object params = joinPoint.getArgs()[0];
        if (StringUtils.isNotNull(params) && params instanceof BaseEntity)
        {
            BaseEntity baseEntity = (BaseEntity) params;
            baseEntity.getParams().put(DATA_SCOPE, "");
        }
    }
}
