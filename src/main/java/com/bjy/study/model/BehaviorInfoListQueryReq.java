package com.bjy.study.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * behaviorInfo 列表请求类
 */
public class BehaviorInfoListQueryReq {

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    private String studentName;//学生姓名

	

    public void validate() {
    	
    }
}
