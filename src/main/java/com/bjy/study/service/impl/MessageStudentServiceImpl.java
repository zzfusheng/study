package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.bjy.study.dao.MessageStudentMapper;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.dto.req.MessageReceiver;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.model.MessageStudent;
import com.bjy.study.service.MessageStudentService;
import com.bjy.study.util.LoginUtils;

@Service
public class MessageStudentServiceImpl implements MessageStudentService {

	@Autowired
	private MessageStudentMapper messageStudentMapper;
	
	@Override
	@Async
	public void log(SendMessageReq req) {
		List<MessageStudent> batchList = new ArrayList<>();
		BaseLoginUser loginUser = LoginUtils.getCurrentUser();
		for(MessageReceiver temp :req.getReceiver()){
			MessageStudent ms = new MessageStudent();
			ms.setClassesId(temp.getClassesId());
			ms.setClassesName(temp.getClassesName());
			ms.setGradeId(temp.getGreadeId());
			ms.setGradeName(temp.getGreadeName());
			ms.setMsg(req.getMsg());
			ms.setPhone(temp.getMobile());
			ms.setSchoolId(loginUser.getSchoolId());
			ms.setSendTime(new Date());
			ms.setStudentId(temp.getId());
			ms.setStudentName(temp.getName());
			ms.setStudentNo(temp.getStudentNo());
			ms.setUserId(loginUser.getId());
			ms.setUserName(loginUser.getName());
			batchList.add(ms);
		}
		if(batchList.size() > 0)messageStudentMapper.batchInsert(batchList);
	}

}
