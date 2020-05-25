package com.bjy.study.dao;

import java.util.List;

import com.bjy.study.dto.req.RoleReq;
import com.bjy.study.model.Role;
import org.apache.ibatis.annotations.Param;

/**
 * 角色dao
 * @author wanghuan
 *
 */
public interface RoleDao {

	/**
	 * 集合查询
	 * @param req
	 * @return
	 */
	public List<Role> queryList(@Param("role")RoleReq req,@Param("schoolId") Long schoolId,int limitStart, int limitEnd);
	/**
	 * 集合数量查询
	 * @param req
	 * @param schoolId
	 * @return
	 */
	public int queryListCount(@Param("role")RoleReq req,@Param("schoolId") Long schoolId);
	
	/**
	 * 新增角色
	 * @param role
	 */
	public void add(Role role);
	
}
