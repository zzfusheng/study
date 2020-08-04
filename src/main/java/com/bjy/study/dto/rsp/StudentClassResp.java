package com.bjy.study.dto.rsp;

import com.bjy.study.model.StudentInfo;

import java.util.List;

public class StudentClassResp {

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }



    private Long classId;

    private String className;

    public List<StudentInfo> getChildren() {
        return children;
    }

    public void setChildren(List<StudentInfo> children) {
        this.children = children;
    }

    private List<StudentInfo> children;
}
