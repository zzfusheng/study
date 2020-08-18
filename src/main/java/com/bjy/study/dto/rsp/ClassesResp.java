package com.bjy.study.dto.rsp;

import com.bjy.study.model.Classes;

public class ClassesResp extends Classes {

    public String getGradeName() {
        return gradeName;
    }

    public void setGradeName(String gradeName) {
        this.gradeName = gradeName;
    }

    private String gradeName;
}
