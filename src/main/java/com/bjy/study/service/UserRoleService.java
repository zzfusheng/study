package com.bjy.study.service;

import java.util.List;

import com.bjy.study.model.UserRole;

public interface UserRoleService {

	void insertBatch(List<UserRole> userRoleList);

	void delelte(Long id);

	List<UserRole> qryRoleByUserId(Long id);

	void delelteByUserId(Long id);

}
