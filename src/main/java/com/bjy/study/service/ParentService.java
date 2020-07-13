package com.bjy.study.service;

import java.util.List;

import com.bjy.study.dto.rsp.StudentRsp;
import com.bjy.study.model.Parent;

public interface ParentService {

	boolean accountIsRight(String account);

	/**
	 * 查询家长信息
	 * @param account
	 * @return
	 */
	Parent queryParentByPhone(String account);

	/**
	 * 根据手机号码查询学生信息
	 * @param account
	 * @return
	 */
	List<StudentRsp> queryStudentsByParentAccount(String account);

}
