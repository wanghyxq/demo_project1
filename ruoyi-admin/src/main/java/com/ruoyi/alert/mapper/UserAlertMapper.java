package com.ruoyi.alert.mapper;

import com.ruoyi.alert.domain.AlertQueryDO;
import com.ruoyi.alert.domain.DetailInfoVO;
import com.ruoyi.alert.domain.UserAlert;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户预警信息Mapper接口
 *
 * @author why
 * @date 2025-08-28
 */
public interface UserAlertMapper
{
    /**
     * 查询用户预警信息
     *
     * @param id 用户预警信息主键
     * @return 用户预警信息
     */
    UserAlert selectUserAlertById(Long id);

    /**
     * 查询用户预警信息列表
     *
     * @param userAlert 用户预警信息
     * @return 用户预警信息集合
     */
    List<UserAlert> selectUserAlertList(UserAlert userAlert);

    /**
     * 查询用户预警与处置信息列表
     *
     * @param userAlert 用户预警信息查询条件
     * @return 用户预警与处置信息
     */
    List<AlertQueryDO> selectUserAndAlertList(UserAlert userAlert);

    /**
     * 查询用户预警与处置信息列表（非人工处置）
     *
     * @param userAlert 用户预警信息查询条件
     * @return 用户预警与处置信息
     */
    List<AlertQueryDO> selectNonManualUserAndAlertList(UserAlert userAlert);


    /**
     * 插入用户预警信息
     *
     * @param userAlert 用户预警信息
     * @return 结果
     */
    int insertUserAlert(UserAlert userAlert);

    /**
     * 修改用户预警信息
     *
     * @param userAlert 用户预警信息
     * @return 结果
     */
    int updateUserAlert(UserAlert userAlert);

    /**
     * 删除用户预警信息
     *
     * @param id 用户预警信息主键
     * @return 结果
     */
    int deleteUserAlertById(Long id);

    /**
     * 批量删除用户预警信息
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteUserAlertByIds(Long[] ids);

    /**
     * 查询用户预警与处置详细信息
     * @param id
     * @return
     */
    DetailInfoVO selectDetailInfoById(Long id);

    /**
     * 查询所有用户预警与处置详细信息列表
     * @param userAlert 用户预警信息查询条件
     * @return
     */
    List<DetailInfoVO> selectDetailInfoList(UserAlert userAlert);


    /**
     * 根据手机号更新用户预警信息
     * @param userAlert 用户预警信息
     * @return 结果
     */
    int updateUserAlertByMsisdn(UserAlert userAlert);

    /**
     * 批量插入用户预警信息
     * @param userAlerts 用户预警信息列表
     * @return 插入记录数
     */
    int batchInsert(@Param("list") List<UserAlert> userAlerts);
}
