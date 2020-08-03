package com.bjy.study.dto.rsp;

import java.io.Serializable;
import java.util.Date;

public class MobileBehaviorInfoDto implements Serializable {
    public Date getBehaviotTime() {
        return behaviotTime;
    }

    public void setBehaviotTime(Date behaviotTime) {
        this.behaviotTime = behaviotTime;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getDetailName() {
        return DetailName;
    }

    public void setDetailName(String detailName) {
        DetailName = detailName;
    }

    public String getTeahcerName() {
        return teahcerName;
    }

    public void setTeahcerName(String teahcerName) {
        this.teahcerName = teahcerName;
    }

    public String getTeahcerComment() {
        return teahcerComment;
    }

    public void setTeahcerComment(String teahcerComment) {
        this.teahcerComment = teahcerComment;
    }

    private Date behaviotTime;

    private String typeName;

    private String DetailName;

    private String teahcerName;

    private String teahcerComment;

    public Long getLongTime() {
        return longTime;
    }

    public void setLongTime(Long longTime) {
        this.longTime = longTime;
    }

    private  Long longTime;

}
