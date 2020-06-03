package com.bjy.study.dto.req;

/**
 * examStudentScore 列表请求类
 */
public class ExamStudentScoreListQueryReq {
   
     private String examName;//考试名称

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public void validate() {
    	
    }
}
