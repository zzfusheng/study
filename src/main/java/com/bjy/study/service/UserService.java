package com.bjy.study.service;

import java.util.Collection;
import java.util.List;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.OpenAccountReq;
import com.bjy.study.dto.req.PwdUpdateReq;
import com.bjy.study.dto.req.UserQryReq;
import com.bjy.study.dto.req.UserRegistReq;
import com.bjy.study.dto.rsp.UserRoleClassRsp;
import com.bjy.study.model.GradeClassMap;
import com.bjy.study.model.User;
import com.bjy.study.model.UserClassMap;

public interface UserService {

	/**
	 * 根据账号查询人员信息
	 * @param account
	 * @return
	 */
	public User queryUserByAccount(String account) throws Exception;
	
	
	/**
	 * 注册
	 * @param req
	 * @return
	 * @throws Exception
	 */
	public ApiResult regist(UserRegistReq req) throws Exception;
	
	
	/**
	 * 系统设置 用户管理
	 */
	public Collection<UserRoleClassRsp> queryUsers(UserQryReq req);
	
	/**
	 * 查询用户所管理的班级
	 * @param userId
	 * @return
	 */
	public List<GradeClassMap> queryClassIds(Long userId);


	public boolean updatePwd(PwdUpdateReq req);


	public void remove(Long id);


	/**
	 * 开户
	 * @param req
	 * @return
	 */
	public ApiResult openAccount(OpenAccountReq req)  throws Exception;


	public ApiResult update(UserRegistReq req);


	public ApiResult qryUserById(String account);
}
