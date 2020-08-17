package com.bjy.study.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.bjy.study.dto.rsp.StudentRsp;
import com.bjy.study.model.GradeClassMap;
import com.bjy.study.model.User;
import com.bjy.study.model.UserClassMap;


public interface UserDao {

	User queryByAccount(@Param("account")String account);

	void insert(User user) throws Exception;
	
	/**
	 * 根据学校查询所有用户
	 * @param schoolId
	 * @param name 
	 * @return
	 */
	List<UserClassMap> queryUsers(@Param("schoolId")Long schoolId, @Param("name")String name);
	
	/**
	 * 查询登录用户的数据权限
	 * @param userId
	 * @return
	 */
	List<GradeClassMap> queryClassIdsByUserId(@Param("userId")Long userId);

	/**
	 * 修改密码
	 * @param account
	 * @param newPwd
	 * @return
	 */
	int updatePwd(@Param("account")String account, @Param("newPwd")String newPwd);

	/**
	 * 删除用户
	 * @param id
	 * @param schoolId
	 */
	void delete(@Param("userId")Long id,@Param("schoolId") Long schoolId);

	void updateUser(@Param("name")String name, @Param("phone")String phone, @Param("id")Long id,@Param("schoolId") Long schoolId);

	/**
	 * 判断家长登录账号是否存在
	 * @param account
	 * @return
	 */
	int queryParentByAccount(@Param("account")String account);

	List<StudentRsp> queryStudentsByAccount(@Param("account")String account);

	User queryUserById(@Param("userId") Long id);

}
