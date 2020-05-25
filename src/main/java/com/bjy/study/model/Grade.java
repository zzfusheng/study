package com.bjy.study.model;

import java.io.Serializable;

import lombok.Data;

@Data
public class Grade implements Serializable{

	private Long id;
	
	private Long schoolId;
	
	private int gradeId;
	
	private String gradeName;//年级名称
}
