package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.bjy.study.common.PageDto;
import com.bjy.study.dao.MessageTeacherMapper;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.dto.req.MessageReceiver;
import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.dto.rsp.MessageTeacherRsp;
import com.bjy.study.model.MessageTeacher;
import com.bjy.study.model.MessageTeacherExample;
import com.bjy.study.service.MessageTeacherService;
import com.bjy.study.util.LoginUtils;

@Service
public class MessageTeacherServiceImpl implements MessageTeacherService {

	@Autowired
	private MessageTeacherMapper messageTeacherMapper;
	
	@Override
	@Async
	public void log(SendMessageReq req) {
		List<MessageTeacher> batchList = new ArrayList<>();
		BaseLoginUser loginUser = LoginUtils.getCurrentUser();
		for(MessageReceiver temp :req.getReceiver()){
			MessageTeacher mt = new MessageTeacher();
			mt.setMsg(req.getMsg());
			mt.setReceiverId(temp.getId());
			mt.setReceiverName(temp.getName());
			mt.setReceiverPhone(temp.getMobile());
			mt.setSchoolId(loginUser.getSchoolId());
			mt.setSendTime(new Date());
			mt.setUserId(loginUser.getId());
			mt.setUserName(loginUser.getName());
			batchList.add(mt);
		}
		if(batchList.size() > 0 ) messageTeacherMapper.batchInsert(batchList);
	}

	@Override
	public List<MessageTeacherRsp> list(MessageReq req) {
		if(req.getPageDto() == null){
			req.setPageDto(new PageDto());
		}
		int count = messageTeacherMapper.qryMessageCount(
				req.getDeptmentId(),
				req.getName(),
				req.getBeginTime(),
				req.getEndTime(),
				LoginUtils.getCurrentUser().getSchoolId());
		req.getPageDto().setCount(count);
		return messageTeacherMapper.qryMessage(
				req.getDeptmentId(),
				req.getName(),
				req.getBeginTime(),
				req.getEndTime(),
				(req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize(),
				req.getPageDto().getPageSize(),LoginUtils.getCurrentUser().getSchoolId());
	}

}
