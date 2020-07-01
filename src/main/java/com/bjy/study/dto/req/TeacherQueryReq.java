package com.bjy.study.dto.req;

import lombok.Data;

@Data
public class TeacherQueryReq {
	
	private String name;
	
	private String phone;
	
	private Long deptmentId;
	
	private String deptmentName;
}
