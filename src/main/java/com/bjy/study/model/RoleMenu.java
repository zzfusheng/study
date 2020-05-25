package com.bjy.study.model;

import java.io.Serializable;

import lombok.Data;

@Data
public class RoleMenu implements Serializable {

	private Long id;
	
	private Long schoolId;
	
	private Long roleId;
	
	private Long menuId;
}
