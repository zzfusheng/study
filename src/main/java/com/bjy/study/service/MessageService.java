package com.bjy.study.service;


import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.MessageExamReq;
import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.SendExamMessageReq;
import com.bjy.study.dto.req.SendMessageReq;

import java.util.List;

public interface MessageService {

	boolean send(SendMessageReq req);
	
	boolean sendCode(String phone,String msg);

	Object list(MessageReq req) throws Exception;

	void sendList(List<SendMessageReq> sendList);

	boolean sendExamMessageList(List<SendExamMessageReq> sendList);
}
