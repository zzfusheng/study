package com.bjy.study.service;

import java.util.List;

import com.bjy.study.dto.req.UserRegistRoleDto;
import com.bjy.study.model.UserClasses;

public interface UserClassesService {

	public List<UserClasses> queryList(UserClasses userClasses);
	
	public int insertBatch(List<UserClasses> list);
	
	public int delete(Long userId,Long schoolId);

	List<UserRegistRoleDto> queryListByUser(UserClasses userClasses);
}
