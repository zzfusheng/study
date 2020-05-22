package com.bjy.study.dto;

import java.io.Serializable;
import java.util.List;

import com.bjy.study.model.GradeClassMap;
import com.bjy.study.model.Menu;

import lombok.Data;

@Data
public class BaseLoginUser implements Serializable{

	private Long id;//用户标识
	
	private Long schoolId;//学校Id
	
	private String account;//用户账号
	
	private String name;//用户姓名
	
	private Long roleId;
	
	private String roleName;
	
	//菜单权限
	private List<Menu> menuList;
	
	//数据权限
	private List<GradeClassMap> gradeClassList;
	
}
