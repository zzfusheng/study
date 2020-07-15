package com.bjy.study.model;

import com.bjy.study.common.PageDto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * behaviorInfo 列表请求类
 */
public class BehaviorInfoListQueryReq {


    private String studentQuery;//学生姓名

    private Long classId;

    private Long gradeId;

    public Long getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(Long schoolId) {
        this.schoolId = schoolId;
    }

    private Long schoolId;

    public String getStudentQuery() {
        return studentQuery;
    }

    public void setStudentQuery(String studentQuery) {
        this.studentQuery = studentQuery;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public void validate() {
    	
    }

    public PageDto getPageDto() {
        return pageDto;
    }

    public void setPageDto(PageDto pageDto) {
        this.pageDto = pageDto;
    }

    private PageDto pageDto;

    public int getBeginLimit() {
        return beginLimit;
    }

    public void setBeginLimit(int beginLimit) {
        this.beginLimit = beginLimit;
    }

    private int beginLimit;

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    private  int pageSize;

    public List<Long> getClassList() {
        return classList;
    }

    public void setClassList(List<Long> classList) {
        this.classList = classList;
    }

    private List<Long> classList;


    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    private  Date startTime;

    private Date endTime;


    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getBehaviorName() {
        return behaviorName;
    }

    public void setBehaviorName(String behaviorName) {
        this.behaviorName = behaviorName;
    }

    private  Long studentId;

    private String behaviorName;
}
