package com.bjy.study.dto.req;

import com.bjy.study.model.Exam;
import com.bjy.study.model.ExamSubject;

import java.util.List;

public class ExamAddReq extends Exam {
    public List<ExamSubject> getSubjectList() {
        return subjectList;
    }

    public void setSubjectList(List<ExamSubject> subjectList) {
        this.subjectList = subjectList;
    }

    private List<ExamSubject> subjectList;


}
