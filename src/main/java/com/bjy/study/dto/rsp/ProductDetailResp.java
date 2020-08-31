package com.bjy.study.dto.rsp;

import com.bjy.study.model.ProductDetail;

public class ProductDetailResp extends ProductDetail {

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getStateName() {
        return stateName;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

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

    private String studentName;

    private String tel;

    private String stateName;

    private String schoolName;

    private Long payStartTime;

    private Long payEndTime;
}
