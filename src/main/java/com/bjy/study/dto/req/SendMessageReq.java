package com.bjy.study.dto.req;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.google.common.base.Preconditions;

import lombok.Data;

@Data
public class SendMessageReq {

	private int type;// 1 教师短信  2 学生短信 3 操行短信 4 成绩短信
	
	private List<MessageReceiver> receiver;
	
	private String msg;
	
	public void validate() {
		Preconditions.checkArgument(null != receiver, "短信接收人不能为空");
		Preconditions.checkArgument(!StringUtils.isEmpty(msg), "信息内容不能为空");
	}
}
