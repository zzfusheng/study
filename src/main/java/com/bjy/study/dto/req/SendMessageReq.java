package com.bjy.study.dto.req;

import java.util.List;

import com.google.common.base.Preconditions;

import lombok.Data;

@Data
public class SendMessageReq {

	private List<String> mobiles;
	
	private String msg;
	
	public void validate() {
		Preconditions.checkArgument(null != mobiles, "发送号码不能为空");
		Preconditions.checkArgument(null != msg, "信息内容不能为空");
	}
}
