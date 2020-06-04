package com.bjy.study.service;

import java.util.List;

import com.bjy.study.model.Classes;

public interface ClassesService {

	public void add(Classes classes);
	
	public void update(Classes classess);
	
	public List<Classes> list(Long gradeId);
	
	public void delete(Long id) throws Exception;

	List<Classes> list(List<Long> classesList,Long schoolId);

	/**
	 * 毕业
	 * @param classList
	 */
	public void graduation(Long gradeId);
	
}
