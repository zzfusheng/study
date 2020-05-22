package com.bjy.study.dto.rsp;

import lombok.Data;

@Data
public class UserRoleClassRsp {
	
	private Long id;
	
	private String name;
	
	private String account;
	
	private String password;
	
	private String roleName;
	
	private String className;
}
