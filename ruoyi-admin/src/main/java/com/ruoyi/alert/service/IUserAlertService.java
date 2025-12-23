package com.ruoyi.alert.service;

import com.ruoyi.alert.domain.AlertQueryDO;
import com.ruoyi.alert.domain.DetailInfoVO;
import com.ruoyi.alert.domain.UserAlert;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 用户预警信息Service接口
 *
 * @author why
 * @date 2025-08-28
 */
public interface IUserAlertService
{

    /**
     * 查询用户预警信息
     *
     * @param id 用户预警信息主键
     * @return 用户预警信息
     */
    public UserAlert selectUserAlertById(Long id);

    /**
     * 查询用户预警信息列表
     *
     * @param userAlert 用户预警信息
     * @return 用户预警信息集合
     */
    public List<UserAlert> selectUserAlertList(UserAlert userAlert);

    /**
     * 查询用户与处置信息列表（非人工处置）
     * @param userAlert
     * @return
     */
    public List<AlertQueryDO> selectNonManualUserAndAlertList(UserAlert userAlert);


    /**
     * 新增用户预警信息
     *
     * @param userAlert 用户预警信息
     * @return 结果
     */
    public int insertUserAlert(UserAlert userAlert);

    /**
     * 查询用户与处置信息列表
     * @param userAlert
     * @return
     */
    public List<AlertQueryDO> selectUserAndAlertList(UserAlert userAlert);

    /**
     * 查询用户预警与处置详细信息
     * @param userAlert
     * @return
     */
    public DetailInfoVO selectDetailInfoById(UserAlert userAlert);

    /**
     * 查询所有用户预警与处置详细信息列表
     * @param userAlert
     * @return
     */
    public List<DetailInfoVO> selectDetailInfoList(UserAlert userAlert);

    /**
     * 导入
     * @param detailInfoList 用户预警信息列表
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importUserAlert(List<DetailInfoVO> detailInfoList, boolean updateSupport, String operName);

    /**
     * 文件下载
     * @param id
     * @param fileName
     * @param response
     */
    public void processFileDownload(Long id, String fileName, HttpServletResponse response) throws IOException;
}
