package com.bjy.study.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * behaviorInfo 列表请求类
 */
public class BehaviorInfoListQueryReq {


    private String studentQuery;//学生姓名

    private Long classId;

    private Long gradeId;

    public Long getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(Long schoolId) {
        this.schoolId = schoolId;
    }

    private Long schoolId;

    public String getStudentQuery() {
        return studentQuery;
    }

    public void setStudentQuery(String studentQuery) {
        this.studentQuery = studentQuery;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public void validate() {
    	
    }
}
