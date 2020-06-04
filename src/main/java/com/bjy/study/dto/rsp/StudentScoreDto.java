package com.bjy.study.dto.rsp;

import java.io.Serializable;
import java.util.List;

public class StudentScoreDto implements Serializable {

    public List<String> getHeadList() {
        return headList;
    }

    public void setHeadList(List<String> headList) {
        this.headList = headList;
    }

    private List<String>  headList;

    public List<StudentExamResp> getExamRespList() {
        return examRespList;
    }

    public void setExamRespList(List<StudentExamResp> examRespList) {
        this.examRespList = examRespList;
    }

    private List<StudentExamResp> examRespList;
}
