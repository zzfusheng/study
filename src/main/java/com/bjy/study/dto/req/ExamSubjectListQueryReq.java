package com.bjy.study.dto.req;

/**
 * examSubject 列表请求类
 */
public class ExamSubjectListQueryReq {

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    private String subjectName;//科目名称

	

    public void validate() {
    	
    }
}
