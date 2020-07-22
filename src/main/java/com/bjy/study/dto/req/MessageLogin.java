package com.bjy.study.dto.req;

import com.google.common.base.Preconditions;

import lombok.Data;

@Data
public class MessageLogin {
 
	private int type;// 1 登录验证码   2 修改密码验证码
	
	private String phone;
	
	private String message;
	
	private String imgCode;
	
	private int isWx;
	
	private String openId;
	
	public void validateSendMsg(){
		Preconditions.checkArgument(null != phone, "号码不能为空");
	}
	
	public void validateLogin(){
		Preconditions.checkArgument(null != phone, "号码不能为空");
		Preconditions.checkArgument(null != message, "短信验证码不能为空");
		if(isWx != 1)Preconditions.checkArgument(null != imgCode, "校验码不能为空");
	}
}
