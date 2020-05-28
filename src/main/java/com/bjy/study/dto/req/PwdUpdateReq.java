package com.bjy.study.dto.req;

import com.google.common.base.Preconditions;

import lombok.Data;

@Data
public class PwdUpdateReq {

	private String account;
	
	private String imgCode;
	
	private String msgCode;
	
	private String newPwd;
	
	private String reNewPwd;
	
	
	public void validate(){
		Preconditions.checkArgument(null !=account , "用户账号不能为空！");
		Preconditions.checkArgument(null != imgCode, "校验码不能为空！");
		Preconditions.checkArgument(null !=msgCode , "短信验证码不能为空！");
		Preconditions.checkArgument(null != newPwd, "新密码不能为空！");
		Preconditions.checkArgument(null != reNewPwd, "确认新密码不能为空！");
	}
}
