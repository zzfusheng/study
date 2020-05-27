package com.bjy.study.dto.req;

/**
 * exam 列表请求类
 */
public class ExamListQueryReq {

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    private String examName;//考试名称

}
