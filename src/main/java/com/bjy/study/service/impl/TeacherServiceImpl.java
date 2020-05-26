package com.bjy.study.service.impl;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bjy.study.dao.TeacherMapper;
import com.bjy.study.dto.req.TeacherQueryReq;
import com.bjy.study.model.Teacher;
import com.bjy.study.model.TeacherExample;
import com.bjy.study.service.TeacherService;
import com.bjy.study.util.LoginUtils;

@Service
public class TeacherServiceImpl implements TeacherService {

	@Autowired
	private TeacherMapper teacherMapper;
	
	@Override
	public List<Teacher> list(TeacherQueryReq req)  {
		TeacherExample example = new TeacherExample();
		TeacherExample.Criteria cri = example.createCriteria();
		if(StringUtils.isNotEmpty(req.getName())) cri.andNameLike("%"+ req.getName() +"%");
		if(StringUtils.isNotEmpty(req.getPhone())) cri.andPhoneLike("%"+ req.getPhone() +"%");
		return teacherMapper.selectByExample(example);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void add(Teacher req) throws Exception{
		req.validate();
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		teacherMapper.insert(req);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void update(Teacher req)throws Exception {
		req.validate();
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		teacherMapper.updateByPrimaryKeySelective(req);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(Long id) throws Exception{
		teacherMapper.deleteByPrimaryKey(id);
	}

}
