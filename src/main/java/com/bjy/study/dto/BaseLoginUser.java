package com.bjy.study.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.bjy.study.model.Menu;
import com.bjy.study.model.Role;

import lombok.Data;

@Data
public class BaseLoginUser implements Serializable{

	private Long id;//用户标识
	
	private Long schoolId;//学校Id
	
	private String schoolName;//学校名称
	
	private String account;//用户账号
	
	private String name;//用户姓名
	
	private String photo;//头像
	
	private Long roleId;//当前角色标识
	
	private String roleName;//当前角色
	
	private List<Menu> fullMenuList;//全量菜单
	
	private List<Menu> menuList;//用户当前菜单权限
	
	private GradeClassesDto gradeClassDto;//当前角色的年级及班级权限
	
	//登录用户所有角色
	private List<Role> roleList;
	
	//角色 所拥有的菜单
	private Map<Long,List<Menu>> totalMenu;
	
	//角色 所拥有的年级及班级权限
	private Map<Long,GradeClassesDto> gradeClassList;
}
