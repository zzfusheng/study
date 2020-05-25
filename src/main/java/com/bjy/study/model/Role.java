package com.bjy.study.model;

import java.io.Serializable;

import com.google.common.base.Preconditions;

import lombok.Data;

/**
 * 角色
 * @author Administrator
 *
 */
@Data
public class Role implements Serializable {
	private Long id;
	
	private Long schoolId;
	
	private String roleName;
	
	private String msg;
	
	// 建班参数校验   注册
    public void validate() {
    	Preconditions.checkArgument(null != schoolId, "学校标识不能为空");
    	Preconditions.checkArgument(null != roleName, "角色不能为空");
    }

	public void validateUpdate() {
		Preconditions.checkArgument(null != id, "角色标识不能为空");
	}
}
