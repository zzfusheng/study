package com.bjy.study.dto.req;

import java.util.Date;
import java.util.List;

/**
 * examStudentScore 列表请求类
 */
public class ExamStudentScoreListQueryReq {
   
     private String examName;//考试名称

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public Long getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(Long schoolId) {
        this.schoolId = schoolId;
    }

    private  Long schoolId;
    public void validate() {
    	
    }


    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    private  Long  examId;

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

    private  Long classId;

    private Long gradeId;

    public String getStudentQuery() {
        return studentQuery;
    }

    public void setStudentQuery(String studentQuery) {
        this.studentQuery = studentQuery;
    }

    private  String studentQuery;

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

    private Date startTime;

    private Date endTime;

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    private Long studentId;
}

