package com.bjy.study.dto.req;

import com.bjy.study.model.StudentInfo;

import java.util.List;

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

    public List<Long> getClassList() {
        return classList;
    }

    public void setClassList(List<Long> classList) {
        this.classList = classList;
    }

    private List<Long> classList;

    public int getAnalyType() {
        return analyType;
    }

    public void setAnalyType(int analyType) {
        this.analyType = analyType;
    }

    private int analyType; //1学校 2年级 3班级

    private List<Long> ids;

	public List<Long> getIds() {
		return ids;
	}

	public void setIds(List<Long> ids) {
		this.ids = ids;
	}


}
