package com.bjy.study.dto.rsp;

import java.util.List;

public class StudentGradeResp {
    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public String getGradeName() {
        return gradeName;
    }

    public void setGradeName(String gradeName) {
        this.gradeName = gradeName;
    }



    private Long gradeId;

    private String gradeName;

    public List<StudentClassResp> getChildren() {
        return children;
    }

    public void setChildren(List<StudentClassResp> children) {
        this.children = children;
    }

    private List<StudentClassResp> children;


}
