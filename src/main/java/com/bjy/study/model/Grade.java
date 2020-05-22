package com.bjy.study.model;

import lombok.Data;

@Data
public class Grade {

	private Long id;
	
	private Long schoolId;
	
	private int gradeId;
	
	private String gradeName;//年级名称
}
