package com.bjy.study.service;


import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.SendMessageReq;

public interface MessageService {

	boolean send(SendMessageReq req);
	
	boolean sendCode(String phone,String msg);

	Object list(MessageReq req) throws Exception;

}
