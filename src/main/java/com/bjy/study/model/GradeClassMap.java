package com.bjy.study.model;

import java.io.Serializable;

import lombok.Data;

@Data
public class GradeClassMap implements Serializable{

	private Long gradeId;
	
	private String gradeName;
	
	private Long classId;
	
	private String className;
	
}
