package com.ruoyi.web.controller.system;

import java.util.List;

import com.ruoyi.alert.utils.DataSecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.SysNotice;
import com.ruoyi.system.service.ISysNoticeService;

/**
 * 公告 信息操作处理
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/notice")
public class SysNoticeController extends BaseController
{
    @Autowired
    private ISysNoticeService noticeService;

    /**
     * 获取通知公告列表
     */
    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysNotice notice)
    {
        startPage();
        List<SysNotice> list = noticeService.selectNoticeList(notice);
        // 漏洞修复：对原始列表进行安全净化
        List<SysNotice> sanitizedList = sanitizeNoticeList(list);
        return getDataTable(sanitizedList);
    }

    /**
     * 净化SysNotice列表，对所有字符串字段进行HTML转义（防XSS）
     */
    private List<SysNotice> sanitizeNoticeList(List<SysNotice> noticeList) {
        if (noticeList == null || noticeList.isEmpty()) {
            return noticeList;
        }
        for (SysNotice notice : noticeList) {
            if (notice.getNoticeTitle() != null) {
                notice.setNoticeTitle(DataSecurityUtils.escapeHtml(notice.getNoticeTitle()));
            }
            if (notice.getNoticeType() != null) {
                notice.setNoticeType(DataSecurityUtils.escapeHtml(notice.getNoticeType()));
            }
            if (notice.getNoticeContent() != null) {
                notice.setNoticeContent(DataSecurityUtils.escapeHtml(notice.getNoticeContent()));
            }
            if (notice.getStatus() != null) {
                notice.setStatus(DataSecurityUtils.escapeHtml(notice.getStatus()));
            }
            if (notice.getCreateBy() != null) {
                notice.setCreateBy(DataSecurityUtils.escapeHtml(notice.getCreateBy()));
            }
            if (notice.getUpdateBy() != null) {
                notice.setUpdateBy(DataSecurityUtils.escapeHtml(notice.getUpdateBy()));
            }
        }
        return noticeList;
    }

    /**
     * 根据通知公告编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @GetMapping(value = "/{noticeId}")
    public AjaxResult getInfo(@PathVariable Long noticeId)
    {
        return success(noticeService.selectNoticeById(noticeId));
    }

    /**
     * 新增通知公告
     */
    @PreAuthorize("@ss.hasPermi('system:notice:add')")
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysNotice notice)
    {
        notice.setCreateBy(getUsername());
        return toAjax(noticeService.insertNotice(notice));
    }

    /**
     * 修改通知公告
     */
    @PreAuthorize("@ss.hasPermi('system:notice:edit')")
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysNotice notice)
    {
        notice.setUpdateBy(getUsername());
        return toAjax(noticeService.updateNotice(notice));
    }

    /**
     * 删除通知公告
     */
    @PreAuthorize("@ss.hasPermi('system:notice:remove')")
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @DeleteMapping("/{noticeIds}")
    public AjaxResult remove(@PathVariable Long[] noticeIds)
    {
        return toAjax(noticeService.deleteNoticeByIds(noticeIds));
    }
}
