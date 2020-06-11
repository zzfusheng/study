package com.bjy.study.dto.req;

import java.io.Serializable;

public class ChangeStudentDto implements Serializable {

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getFromGradeId() {
        return fromGradeId;
    }

    public void setFromGradeId(Long fromGradeId) {
        this.fromGradeId = fromGradeId;
    }

    public Long getFromClassId() {
        return fromClassId;
    }

    public void setFromClassId(Long fromClassId) {
        this.fromClassId = fromClassId;
    }

    private Long studentId;
    private  Long fromGradeId;
    private  Long fromClassId;
}
