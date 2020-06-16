package com.bjy.study.dto.req;

public class MessageExamReq extends MessageReq{
    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    private  Long examId;
    private  String examName;
}
