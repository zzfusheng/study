package com.bjy.study.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.bjy.study.model.Menu;

public interface MenuDao {
	
	public List<Menu> queryUserMenu(@Param("roleId")Long roleId,@Param("schoolId")Long schoolId);
	
	public List<Menu> qryList();

	public List<Menu> qryList(@Param("schoolId")Long schoolId);

}
