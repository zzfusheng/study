package com.bjy.study.dto.req;

import com.bjy.study.model.StudentInfo;

public class StudentInfoListQueryReq extends StudentInfo {

    //班主任查询参数
    private String teacherQuery;

    private  String studentQuery;

    public String getTeacherQuery() {
        return teacherQuery;
    }

    public void setTeacherQuery(String teacherQuery) {
        this.teacherQuery = teacherQuery;
    }

    public String getStudentQuery() {
        return studentQuery;
    }

    public void setStudentQuery(String studentQuery) {
        this.studentQuery = studentQuery;
    }

    @Override
    public Long getSchoolId() {
        return schoolId;
    }

    @Override
    public void setSchoolId(Long schoolId) {
        this.schoolId = schoolId;
    }

    private  Long schoolId;
}
