package com.bjy.study.service;

import java.util.List;

import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.ParentMessageReq;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.dto.req.UserMessageReq;
import com.bjy.study.model.MessageStudent;

public interface MessageStudentService {

	public void log(SendMessageReq req);

	public List<MessageStudent> list(MessageReq req);

	public List<MessageStudent> queryListByParentAcount(ParentMessageReq req);

	public List<MessageStudent> userMessageList(UserMessageReq req);
	
}
