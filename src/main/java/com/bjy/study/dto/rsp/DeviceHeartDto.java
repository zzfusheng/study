package com.bjy.study.dto.rsp;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class DeviceHeartDto implements Serializable {

    private String deviceId;

private Date createDate;
}
