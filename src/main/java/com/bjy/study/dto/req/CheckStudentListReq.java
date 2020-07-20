package com.bjy.study.dto.req;

import java.util.List;

import lombok.Data;

@Data
public class CheckStudentListReq {
	
	private String date;
	
	private List<Long> classId;
	
	private Integer status;
	
}
