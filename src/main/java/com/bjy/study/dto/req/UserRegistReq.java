package com.bjy.study.dto.req;

import java.util.List;

import com.google.common.base.Preconditions;

import lombok.Data;

@Data
public class UserRegistReq {

	private Long id;//用户标识
	
	private String phone;
	
	private String name;
	
	private List<UserRegistRoleDto> userRoleList;

	public void validate(){
		Preconditions.checkArgument(null != phone, "号码不能为空");
		Preconditions.checkArgument(null != name, "姓名不能为空");
		Preconditions.checkArgument(null != userRoleList, "角色信息不能为空");
	}
}
