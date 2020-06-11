package com.bjy.study.dto.req;

import java.io.Serializable;

public class StudentClassDTO implements Serializable {
    private Long[] studentsId;
    private Long fromClassId;
    private Long toClassId;

    public Long getToGradeId() {
        return toGradeId;
    }

    public void setToGradeId(Long toGradeId) {
        this.toGradeId = toGradeId;
    }

    public Long getFromGradeId() {
        return fromGradeId;
    }

    public void setFromGradeId(Long fromGradeId) {
        this.fromGradeId = fromGradeId;
    }

    private Long toGradeId;
    private  Long fromGradeId;

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    private String remark;

    public Long[] getStudentsId() {
        return studentsId;
    }

    public void setStudentsId(Long[] studentsId) {
        this.studentsId = studentsId;
    }

    public Long getFromClassId() {
        return fromClassId;
    }

    public void setFromClassId(Long fromClassId) {
        this.fromClassId = fromClassId;
    }

    public Long getToClassId() {
        return toClassId;
    }

    public void setToClassId(Long toClassId) {
        this.toClassId = toClassId;
    }




}
