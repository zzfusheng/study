package com.bjy.study.dto.req;

import com.bjy.study.common.PageDto;

import java.io.Serializable;

public class ExamMoblieListReq implements Serializable {
    public PageDto getPageDto() {
        return pageDto;
    }

    public void setPageDto(PageDto pageDto) {
        this.pageDto = pageDto;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Long getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(Long schoolId) {
        this.schoolId = schoolId;
    }

    private PageDto pageDto;

    private  Long studentId;
    private  Long examId;

    private  Long schoolId;
}
