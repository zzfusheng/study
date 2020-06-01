package com.bjy.study.dto.req;

import lombok.Data;

@Data
public class UserRegistRoleDto {

	private Long roleId;
	
	private String roleName;
	
	private Long gradeId;
	
	private String gradeName;
	
	private Long classesId;
	
	private String classesName;
	
}
