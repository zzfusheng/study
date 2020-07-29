package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.dao.ParentMapper;
import com.bjy.study.dao.UserDao;
import com.bjy.study.dto.rsp.StudentRsp;
import com.bjy.study.model.Parent;
import com.bjy.study.model.ParentExample;
import com.bjy.study.service.ParentService;

@Service
public class ParentServiceImpl implements ParentService {

	
	@Autowired
	private  UserDao userDao;
	
	@Autowired
	private ParentMapper parentMapper;
	
	@Override
	public boolean accountIsRight(String account) {
		int result = userDao.queryParentByAccount(account);
		if(result < 1)
			return false;
		else
			return true;
	}

	@Override
	public Parent queryParentByPhone(String account) {
		ParentExample example = new ParentExample();
		ParentExample.Criteria cri = example.createCriteria();
		cri.andTelEqualTo(account);
		cri.andIsDeleteEqualTo(0);
		List<Parent> parents = parentMapper.selectByExample(example);
		if(parents == null || parents.size() ==0) return null;
		return parents.get(0);
	}

	@Override
	public List<StudentRsp> queryStudentsByParentAccount(String account) {
		return userDao.queryStudentsByAccount(account);
	}

	@Override
	public List<Parent> queryParentByStudentId(Long studentId) {
		ParentExample example = new ParentExample();
		ParentExample.Criteria cri = example.createCriteria();
		cri.andStudentIdEqualTo(studentId);
		cri.andIsDeleteEqualTo(0);
		List<Parent> parents = parentMapper.selectByExample(example);
		if(parents == null || parents.size() ==0) return null;
		return parents;
	}

}
