package com.bjy.study.dto.rsp;

import java.util.Map;

import lombok.Data;

@Data
public class TeacherImageResult {

	private int total;
	
	private int success;
	
	private int fail;
	
	private Map<String,String> failDetail;
	
}
