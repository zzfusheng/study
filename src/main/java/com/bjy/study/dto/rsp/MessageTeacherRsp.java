package com.bjy.study.dto.rsp;

import java.util.Date;

import lombok.Data;

@Data
public class MessageTeacherRsp {

	private String name;
	
	private String userCode;
	
	private String deptmentName;
	
	private String phone;
	
	private String msg;
	
	private Date sendTime;
}
