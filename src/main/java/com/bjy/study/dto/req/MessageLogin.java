package com.bjy.study.dto.req;

import com.google.common.base.Preconditions;

import lombok.Data;

@Data
public class MessageLogin {

	private String phone;
	
	private String message;
	
	public void validateSendMsg(){
		Preconditions.checkArgument(null != phone, "号码不能为空");
	}
	
	public void validateLogin(){
		Preconditions.checkArgument(null != phone, "号码不能为空");
		Preconditions.checkArgument(null != message, "验证码不能为空");
	}
}
