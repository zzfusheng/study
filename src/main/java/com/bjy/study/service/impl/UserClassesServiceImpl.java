package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.dao.UserClassesMapper;
import com.bjy.study.dto.req.UserRegistRoleDto;
import com.bjy.study.model.UserClasses;
import com.bjy.study.model.UserClassesExample;
import com.bjy.study.service.UserClassesService;

@Service
public class UserClassesServiceImpl implements UserClassesService {

	@Autowired
	private UserClassesMapper userClassesMapper;

	@Override
	public List<UserClasses> queryList(UserClasses userClasses) {
		UserClassesExample example = new UserClassesExample();
		UserClassesExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(userClasses.getSchoolId());
		cri.andIsGraduEqualTo(0);
		if(userClasses.getUserId() != null)cri.andUserIdEqualTo(userClasses.getUserId());
		List<UserClasses> list = userClassesMapper.selectByExample(example);
		return list;
	}
	
	@Override
	public List<UserRegistRoleDto> queryListByUser(UserClasses userClasses) {
		List<UserRegistRoleDto> list = userClassesMapper.selectUserClassesDetails(userClasses.getSchoolId(),userClasses.getUserId());
		return list;
	}

	@Override
	public int insertBatch(List<UserClasses> list) {
		return userClassesMapper.insertBatch(list);
	}

	@Override
	public int delete(Long userId, Long schoolId) {
		UserClassesExample example = new UserClassesExample();
		UserClassesExample.Criteria cri = example.createCriteria();
		cri.andUserIdEqualTo(userId);
		cri.andSchoolIdEqualTo(schoolId);
		return userClassesMapper.deleteByExample(example);
	}
	
	
}
