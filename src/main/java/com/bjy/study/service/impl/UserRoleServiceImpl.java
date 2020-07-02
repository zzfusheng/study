package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.dao.UserRoleMapper;
import com.bjy.study.model.UserRole;
import com.bjy.study.model.UserRoleExample;
import com.bjy.study.service.UserRoleService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserRoleServiceImpl implements UserRoleService {
	@Autowired
	private UserRoleMapper UserRoleMapper;

	@Override
	public void insertBatch(List<UserRole> userRoleList) {
		UserRoleMapper.insertBatch(userRoleList);
	}

	@Override
	public void delelte(Long id) {
		UserRoleExample example = new UserRoleExample();
		UserRoleExample.Criteria cri = example.createCriteria();
		cri.andUserIdEqualTo(id);
		UserRoleMapper.deleteByExample(example);
	}

	@Override
	public List<UserRole> qryRoleByUserId(Long id) {
		UserRoleExample example = new UserRoleExample();
		example.setDistinct(true);
		UserRoleExample.Criteria cri = example.createCriteria();
		cri.andUserIdEqualTo(id);
		List<UserRole> result  = UserRoleMapper.selectByExampleNew(example);
		return result;
	}

	@Override
	public void delelteByUserId(Long id) {
		UserRoleExample example = new UserRoleExample();
		UserRoleExample.Criteria cri = example.createCriteria();
		cri.andUserIdEqualTo(id);
		UserRoleMapper.deleteByExample(example);
	}
}
