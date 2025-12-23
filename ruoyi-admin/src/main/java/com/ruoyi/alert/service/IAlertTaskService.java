package com.ruoyi.alert.service;

import com.ruoyi.alert.domain.AlertTask;

/**
 * 预警任务处理信息Service接口
 *
 * @author why
 * @date 2025-08-28
 */
public interface IAlertTaskService {

    /**
     * 根据序号查询处置信息
     *
     * @param id 序号
     * @return 预警任务处理信息
     */
    public AlertTask selectAlertTaskById(Long id);

    /**
     * 新增预警处置信息
     *
     * @param alertTask 预警处置信息
     * @return 结果
     */
    public int insertAlertTask(AlertTask alertTask);

    /**
     * 修改预警处置信息
     *
     * @param alertTask
     * @return 结果
     */
    public int updateAlertTask(AlertTask alertTask);

}
