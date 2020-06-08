package com.bjy.study.service;

import java.util.List;

import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.dto.rsp.MessageTeacherRsp;
import com.bjy.study.model.MessageTeacher;

public interface MessageTeacherService {

	public void log(SendMessageReq req);

	public List<MessageTeacherRsp> list(MessageReq req);
	
}
