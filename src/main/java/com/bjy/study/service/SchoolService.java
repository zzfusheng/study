package com.bjy.study.service;

import java.util.List;

import com.bjy.study.model.School;

public interface SchoolService {
	
	public List<School> qryById(Long id);

	public int insert(School school) throws Exception;
	
	public int update(School school) throws Exception;
}
