package com.bjy.study.model;

import java.io.Serializable;

import lombok.Data;

@Data
public class UserClassMap implements Serializable{
	
	private Long id;
	
	private String name;
	
	private String account;
	
	private String password;
	
	private int gender;
	
	private String roleName;
	
	private String className;
}
