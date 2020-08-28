package com.bjy.study.dto.rsp;

import java.io.Serializable;
import java.util.Date;

public class DeviceHeartListResp implements Serializable {

    public Long getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(Long schoolId) {
        this.schoolId = schoolId;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }



    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    private Long schoolId;


    private String schoolName;

    private  String deviceName;

    public Long getHeartTime() {
        return heartTime;
    }

    public void setHeartTime(Long heartTime) {
        this.heartTime = heartTime;
    }

    private Long heartTime;

    private String deviceId;
}
