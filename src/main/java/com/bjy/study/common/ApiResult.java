package com.bjy.study.common;

import lombok.Data;

@Data
public class ApiResult {

	private int code;
	
	private String msg;
	
	private Object data;
	
	private PageDto pageDto;
	
	public ApiResult(int code, String msg, Object data,PageDto pageDto){
		this.code = code;
		this.msg = msg;
		this.data = data;
		this.pageDto = pageDto;
	}
}
