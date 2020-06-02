package com.bjy.study.dto.req;

import com.bjy.study.model.School;
import com.google.common.base.Preconditions;

import lombok.Data;

@Data
public class OpenAccountReq {

	private String phone;
	
	private String name;
	
	private School school;
	
	private Integer grageType;// 1 小学六年制   2 初中三年制  3 高中三年制  4 小学初中九年制   
	
	public void validate(){
		Preconditions.checkArgument(null !=phone , "用户账号不能为空！");
		Preconditions.checkArgument(null != name, "姓名不能为空！");
		Preconditions.checkArgument(null !=school , "学校信息不能为空！");
		Preconditions.checkArgument(null != grageType, "学校规模不能为空！");
	}
}
