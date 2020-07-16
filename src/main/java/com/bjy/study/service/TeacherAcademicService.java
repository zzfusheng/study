package com.bjy.study.service;

import java.util.List;

import com.bjy.study.dto.req.TeacherAcademicListReq;
import com.bjy.study.model.TeacherAcademic;

public interface TeacherAcademicService {

	void add(TeacherAcademic req);

	void update(TeacherAcademic req);

	void delete(TeacherAcademic req);

	List<TeacherAcademic> list(TeacherAcademicListReq req);

}
