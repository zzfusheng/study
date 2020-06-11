package com.bjy.study.dto.req;

import java.io.Serializable;
import java.util.List;

public class StudentClassDTO implements Serializable {
    public List<ChangeStudentDto> getChangeList() {
        return changeList;
    }

    public void setChangeList(List<ChangeStudentDto> changeList) {
        this.changeList = changeList;
    }

    private List<ChangeStudentDto> changeList;
    private Long toClassId;

    public Long getToGradeId() {
        return toGradeId;
    }

    public void setToGradeId(Long toGradeId) {
        this.toGradeId = toGradeId;
    }

    private Long toGradeId;

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    private String remark;



    public Long getToClassId() {
        return toClassId;
    }

    public void setToClassId(Long toClassId) {
        this.toClassId = toClassId;
    }




}
