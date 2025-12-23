package com.ruoyi.alert.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 数据接入实体类
 */
@Data
public class UserAlertDTO {
    @JsonProperty("MSISDN")
    private String msisdn;
    
    @JsonProperty("CITY")
    private String city;
    
    @JsonProperty("TYPE")
    private String type;
    
    @JsonProperty("HOST")
    private String host;
    
    @JsonProperty("CN_NAME")
    private String cnName;
    
    @JsonProperty("SUBCAT")
    private String subcat;
    
    @JsonProperty("PROTOCOL")
    private String protocol;
    
    @JsonProperty("CNT")
    private Long cnt;
    
    @JsonProperty("START_TIME")
    private String startTime;
    
    @JsonProperty("END_TIME")
    private String endTime;
    
    @JsonProperty("BASE_CITY")
    private String baseCity;
    
    @JsonProperty("BASE_COUTRY")
    private String baseCoutry;  // 注意：源数据中拼写为COUTRY而非COUNTY
    
    @JsonProperty("BASE_ADCODE")
    private String baseAdcode;
    
    @JsonProperty("BASE_TOWN")
    private String baseTown;
    
    @JsonProperty("BASE_TOWNCODE")
    private String baseTowncode;
    
    @JsonProperty("DATE_TERM")
    private String dataTerm;
}
