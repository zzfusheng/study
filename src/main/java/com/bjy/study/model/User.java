package com.bjy.study.model;

import java.io.Serializable;
import java.util.Date;

import com.google.common.base.Preconditions;

import lombok.Data;

/**
 * 用户信息
 * @author wanghuan
 *
 */
@Data
public class User implements Serializable{

	private Long id;//人员标识
	
	private Long schoolId;//学校标识
	
	private String name;//姓名
	
	private String account;//账号
	
	private String password;//密码
	
	private int gender;//性别 1 男  2 女
	
	private Long roleId;//角色标识
	
	private String roleName;//角色名称
	
	private Date createTime;
	
	private Long updateUser;
	
	private Date updateTime;
	
	private int isWx;// 1为微信 其他为非微信
	
	// 建班参数校验   注册
    public void validate() {
    	Preconditions.checkArgument(null != name, "姓名不能为空");
    	Preconditions.checkArgument(null != account, "账号不能为空");
    	Preconditions.checkArgument(null != password, "密码不能为空");
    	Preconditions.checkArgument(null != roleId, "角色不能为空");
    	Preconditions.checkArgument(null != roleName, "角色不能为空");
    }
    
 // 建班参数校验   登录
    public void validateLogin() {
    	Preconditions.checkArgument(null != account, "账号不能为空");
    	Preconditions.checkArgument(null != password, "密码不能为空");
    }
}
