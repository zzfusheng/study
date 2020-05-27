package com.bjy.study.service;

import java.util.List;

import com.bjy.study.dto.req.SendMessageReq;

public interface MessageService {

	boolean send(SendMessageReq req);

}
