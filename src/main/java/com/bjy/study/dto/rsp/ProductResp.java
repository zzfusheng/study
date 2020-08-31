package com.bjy.study.dto.rsp;

import com.bjy.study.model.Product;

public class ProductResp  extends Product {
    public String getSchoolName() {
        return schoolName;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

    public String getStateName() {
        return stateName;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    private String schoolName;

    private String stateName;

    public Long getPayStartTime() {
        return payStartTime;
    }

    public void setPayStartTime(Long payStartTime) {
        this.payStartTime = payStartTime;
    }

    public Long getPayEndTime() {
        return payEndTime;
    }

    public void setPayEndTime(Long payEndTime) {
        this.payEndTime = payEndTime;
    }

    private Long payStartTime;

    private  Long payEndTime;
}
