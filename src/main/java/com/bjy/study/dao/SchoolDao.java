package com.bjy.study.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.bjy.study.model.School;

public interface SchoolDao {
	
	public List<School> qryById(@Param("id")Long id);

	public int insert(School school);
	
	public int update(School school);
}
