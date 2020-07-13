package com.bjy.study.dto.req;

import com.google.common.base.Preconditions;

import lombok.Data;

@Data
public class ParentLoginReq {

	private String account;
	
	private int code;//验证码
	
	private String openId;
	
	private Long studentId;
	
	public void validateLogin() {
    	Preconditions.checkArgument(null != account, "账号不能为空");
    	Preconditions.checkArgument(0 != code, "验证码不能为空");
    }
	
}
