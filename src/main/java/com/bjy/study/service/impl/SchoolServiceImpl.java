package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.dao.SchoolDao;
import com.bjy.study.model.School;
import com.bjy.study.service.SchoolService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SchoolServiceImpl implements SchoolService {

	@Autowired
	private SchoolDao schoolDao;
	
	@Override
	public List<School> qryById(Long id) {
		return schoolDao.qryById(id);
	}

	@Override
	public int insert(School school) throws Exception{
		return schoolDao.insert(school);
	}

	@Override
	public int update(School school) throws Exception{
		return schoolDao.update(school);
	}

}
