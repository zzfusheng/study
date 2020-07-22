package com.bjy.study.dto.req;

import lombok.Data;

@Data
public class WxUserCodeReq {

	private String code;
	
	private int type;//1 家长登录  2 老师登录
}
