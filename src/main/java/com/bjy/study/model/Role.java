package com.bjy.study.model;

import lombok.Data;

/**
 * 角色
 * @author Administrator
 *
 */
@Data
public class Role {
	private Long id;
	
	private Long schoolId;
	
	private String roleName;
	
	private String msg;
}
