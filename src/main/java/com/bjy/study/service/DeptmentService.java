package com.bjy.study.service;

import java.util.List;

import com.bjy.study.dto.rsp.DeptTeacher;
import com.bjy.study.model.Deptment;

public interface DeptmentService {

	List<Deptment> list();

	void add(Deptment req) throws Exception;

	void update(Deptment req)  throws Exception;

	void delete(Long id)  throws Exception;

	List<DeptTeacher> listAndTeacher();

}
