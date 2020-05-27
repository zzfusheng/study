package com.bjy.study.dto.req;

import lombok.Data;

@Data
public class MessageReceiver {

	private Long id;//接收人标识
	
	private String name;//接收人姓名
	
	private String mobile;//接收人电话
	
	/* 以下为发送学生家长短信使用 */
	private String studentNo;
	
	private Long greadeId;
	
	private String greadeName;
	
	private Long classesId;
	
	private String classesName;
	
	
}
