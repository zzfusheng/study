package com.bjy.study.model;

import java.io.Serializable;

import lombok.Data;

@Data
public class Menu implements Serializable{

	private Long id;
	
	private Long schoolId;
	
	private Long parentId;
	
	private String menuName;
	
	private String url;
}
