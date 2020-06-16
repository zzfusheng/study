package com.bjy.study.dto.rsp;

import java.util.Set;

import lombok.Data;

@Data
public class UserRoleClassRsp {
	
	private Long id;
	
	private String name;
	
	private String account;
	
	private String password;
	
	private String roleName;
	
	private Set<String> roleNameList;
	
	private String className;
	
	private Set<String> classNameList;
}
