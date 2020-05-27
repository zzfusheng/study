package com.bjy.study.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.bjy.study.dao.MessageSystemMapper;
import com.bjy.study.model.MessageSystem;
import com.bjy.study.service.MessageSystemService;

@Service
public class MessageSystemServiceImpl implements MessageSystemService {

	@Autowired
	MessageSystemMapper mapper;
	
	@Override
	@Async
	public void log(MessageSystem req) {
		mapper.insert(req);
	}

}
