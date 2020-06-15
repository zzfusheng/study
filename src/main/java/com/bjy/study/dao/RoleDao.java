package com.bjy.study.dao;

import java.util.List;

import com.bjy.study.dto.req.RoleReq;
import com.bjy.study.model.Role;
import com.bjy.study.model.RoleMenu;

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
	public List<Role> queryList(@Param("role")RoleReq req,@Param("schoolId") Long schoolId,@Param("limitStart")int limitStart, @Param("limitEnd")int limitEnd);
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
	
	/**
	 * 角色修改
	 * @param role
	 */
	public void update(Role role);
	
	
	public void deleteRoleMenu(@Param("schoolId")Long schoolId,@Param("roleId")Long roleId);
	
	/**
	 * 批量插入菜单角色关系
	 * @param list
	 * @return
	 */
	public int insertBatch(@Param("list")List<RoleMenu> list);
	
	/**
	 * 查询角色菜单关系
	 * @param req
	 * @param schoolId
	 * @return
	 */
	public List<RoleMenu> qryRoleMenu(@Param("roleId")Long roleId, @Param("schoolId")Long schoolId);
	
	/**
	 * 角色下的用户数量查询
	 * @param schoolId
	 * @param roleId
	 * @return
	 */
	public int roleUserCount(@Param("schoolId")Long schoolId, @Param("roleId")Long roleId);
	
	/**
	 * 根据id集合查询所有角色
	 * @param roleIdList
	 * @param schoolId 
	 * @return
	 */
	public List<Role> queryListByIds(@Param("list")List<Long> roleIdList, @Param("schoolId")Long schoolId);
	
	public void deleteRole(@Param("schoolId")Long schoolId,@Param("roleId")Long roleId);
	
}
