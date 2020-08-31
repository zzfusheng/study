package com.bjy.study.dto.rsp;

import com.bjy.study.model.CheckStudent;

public class CheckStudentResp extends CheckStudent {
    public Long getCheckTimeLong() {
        return checkTimeLong;
    }

    public void setCheckTimeLong(Long checkTimeLong) {
        this.checkTimeLong = checkTimeLong;
    }

    private Long checkTimeLong;


}
