package com.ruoyi.alert.service.impl;

import com.ruoyi.alert.domain.AlertTask;
import com.ruoyi.alert.mapper.AlertTaskMapper;
import com.ruoyi.alert.service.IAlertTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


/**
 * 预警任务处理信息Service业务层处理
 *
 * @author why
 * @date 2025-08-28
 */
@Service
@RequiredArgsConstructor
public class AlertTaskServiceImpl implements IAlertTaskService {

    private final AlertTaskMapper alertTaskMapper;

    /**
     * 根据id号查询预警处置信息
     *
     * @param id
     * @return 预警处置信息
     */
    @Override
    public AlertTask selectAlertTaskById(Long id) {
        return alertTaskMapper.selectAlertTaskById(id);
    }

    /**
     * 新增预警处置信息
     *
     * @param alertTask 预警处置信息
     * @return 结果
     */
    @Override
    public int insertAlertTask(AlertTask alertTask) {
        return alertTaskMapper.insertAlertTask(alertTask);
    }

    /**
     * 修改预警处置信息
     *
     * @param alertTask
     * @return 结果
     */
    @Override
    public int updateAlertTask(AlertTask alertTask) {
        // 业务验证
        validateAlertTask(alertTask);
        return alertTaskMapper.updateAlertTask(alertTask);
    }

    /**
     * 验证预警任务数据的业务逻辑
     */
    private void validateAlertTask(AlertTask alertTask) {
        // 验证反馈结果的范围（1:未被骗, 2:已被骗, 3:未知）
        if (alertTask.getFeedbackResult() != null &&
                (alertTask.getFeedbackResult() < 1 || alertTask.getFeedbackResult() > 3)) {
            throw new IllegalArgumentException("反馈结果参数不正确");
        }

        // 当见面结果为"暂未见面"时，必须设置回访为"是"
        if (alertTask.getMeetResult() != null && alertTask.getMeetResult() == 2) {
            if (alertTask.getIsFollowUp() == null || alertTask.getIsFollowUp() != 1) {
                throw new IllegalArgumentException("见面结果为'暂未见面'时，必须设置回访为'是'");
            }
        }
        // 其他
    }

}
