package com.bjy.study.dto.rsp;

import com.bjy.study.model.ClassSchedule;

public class ClassScheduleResp extends ClassSchedule {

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

    private String className;

    private String gradeName;
}
