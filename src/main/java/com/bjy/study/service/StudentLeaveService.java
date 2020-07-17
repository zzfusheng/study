package com.bjy.study.service;

import java.util.List;

import com.bjy.study.model.StudentLeave;

public interface StudentLeaveService {

	void add(StudentLeave req)  throws Exception;

	List<StudentLeave> listByClassId(StudentLeave req);

}
