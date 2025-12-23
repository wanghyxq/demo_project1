package com.ruoyi.alert.utils;

import com.ruoyi.alert.domain.UserAlert;
import com.ruoyi.alert.domain.dto.UserAlertDTO;

/**
 * 预警数据转换
 */
public class AlertDataConverter {
    
    public static UserAlert convertToEntity(UserAlertDTO dto) {
        return UserAlert.builder()
                .msisdn(dto.getMsisdn())
                .city(dto.getCity())
                .type(dto.getType())
                .host(dto.getHost())
                .cnName(dto.getCnName())
                .subcat(dto.getSubcat())
                .protocol(dto.getProtocol())
                .cnt(dto.getCnt())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .baseCity(dto.getBaseCity())
                .baseCoutry(dto.getBaseCoutry())
                .baseAdcode(dto.getBaseAdcode())
                .baseTown(dto.getBaseTown())
                .baseTowncode(dto.getBaseTowncode())
                .dataTerm(dto.getDataTerm())
                .build();
    }
}
