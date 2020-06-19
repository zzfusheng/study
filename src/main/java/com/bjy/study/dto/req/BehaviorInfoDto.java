package com.bjy.study.dto.req;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class BehaviorInfoDto implements Serializable {
    private List<StudentInfoDto> infoDtoList;

    private Long typeId;

    private Long detailId;
    private String typeName;

    private  String detailName;

    private String direction;

    private String teacherComment;

    private Integer isSend;

    public Date getBehaviorTime() {
        return behaviorTime;
    }

    public void setBehaviorTime(Date behaviorTime) {
        this.behaviorTime = behaviorTime;
    }

    private Date behaviorTime;

    public Long getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(Long schoolId) {
        this.schoolId = schoolId;
    }

    private Long schoolId;

    public List<StudentInfoDto> getInfoDtoList() {
        return infoDtoList;
    }

    public void setInfoDtoList(List<StudentInfoDto> infoDtoList) {
        this.infoDtoList = infoDtoList;
    }

    public Long getTypeId() {
        return typeId;
    }

    public void setTypeId(Long typeId) {
        this.typeId = typeId;
    }

    public Long getDetailId() {
        return detailId;
    }

    public void setDetailId(Long detailId) {
        this.detailId = detailId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getDetailName() {
        return detailName;
    }

    public void setDetailName(String detailName) {
        this.detailName = detailName;
    }

    public String getDirection() {
            return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }

    public Integer getIsSend() {
        return isSend;
    }

    public void setIsSend(Integer isSend) {
        this.isSend = isSend;
    }
}
