package com.bjy.study.service;

import java.util.List;

import com.bjy.study.dto.req.TeacherQueryReq;
import com.bjy.study.model.Teacher;

public interface TeacherService {

	List<Teacher> list(TeacherQueryReq req);

	void add(Teacher req) throws Exception;

	void update(Teacher req) throws Exception;

	void delete(Long id) throws Exception;

}
