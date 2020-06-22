package com.bjy.study.dto.req;

import lombok.Data;

@Data
public class GradeClassesUpdateReq {
	
	private Long gradeId;
	
	private String gradeName;
	
	private Long classesId;
	
	private String classesName; 
}
