package com.bjy.study.dto.req;

import lombok.Data;

@Data
public class CheckStudentListReq {
	
	private String date;
	
	private Long classId;
	
	private Integer status;
	
}
