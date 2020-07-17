package com.bjy.study.service;


import java.util.List;

import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.SendExamMessageReq;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.dto.req.UserMessageReq;
import com.bjy.study.model.MessageStudent;

public interface MessageService {

	boolean send(SendMessageReq req);
	
	boolean sendCode(String phone,String msg);

	Object list(MessageReq req) throws Exception;

	void sendList(List<SendMessageReq> sendList);

	boolean sendExamMessageList(List<SendExamMessageReq> sendList);

	List<MessageStudent> userMessageList(UserMessageReq req);
}
