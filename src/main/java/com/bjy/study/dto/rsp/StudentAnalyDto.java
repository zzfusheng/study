package com.bjy.study.dto.rsp;

import java.io.Serializable;

public class StudentAnalyDto implements Serializable {

    public Long getManCount() {
        return manCount;
    }

    public void setManCount(Long manCount) {
        this.manCount = manCount;
    }

    public Long getWomanCount() {
        return womanCount;
    }

    public void setWomanCount(Long womanCount) {
        this.womanCount = womanCount;
    }

    public Long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Long totalCount) {
        this.totalCount = totalCount;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getGradeName() {
        return gradeName;
    }

    public void setGradeName(String gradeName) {
        this.gradeName = gradeName;
    }

    private Long manCount;

    private Long womanCount;

    private Long totalCount;

    private String schoolName;
   private String className;
    private  String gradeName;
}
