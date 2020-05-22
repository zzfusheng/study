package com.bjy.study.model;

import lombok.Data;

@Data
public class Classes {

	private Long id;
	
	private Long schoolId;
	
	private Long gradeId;
	
	private String classCode;//班号
	
	private String className;//班级名称
}
