package com.bjy.study.dto.rsp;

import java.io.Serializable;
import java.util.Date;

public class MobileExamScoreResp implements Serializable {

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    private  Long examId;

    private Date creationDate;
}
