package com.ruoyi.alert.mapper;

import com.ruoyi.alert.domain.AlertTask;

/**
 * 预警处置信息Mapper接口
 *
 * @author why
 * @date 2025-08-28
 */
public interface AlertTaskMapper {

    /**
     * 根据序号号查询预警处置信息
     *
     * @param id
     * @return 预警处置信息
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
