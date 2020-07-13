package com.bjy.study.dto.rsp;

import java.io.Serializable;

public class StudentTotalScoreDto implements Serializable {

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(String totalScore) {
        this.totalScore = totalScore;
    }

    private  Long studentId;

    private String totalScore;
}
