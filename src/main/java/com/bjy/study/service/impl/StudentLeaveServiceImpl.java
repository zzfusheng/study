package com.bjy.study.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bjy.study.common.PageDto;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dao.StudentLeaveMapper;
import com.bjy.study.dto.req.MessageReceiver;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.model.StudentInfoExample;
import com.bjy.study.model.StudentLeave;
import com.bjy.study.model.StudentLeaveExample;
import com.bjy.study.service.CheckStudentService;
import com.bjy.study.service.MessageService;
import com.bjy.study.service.StudentLeaveService;
import com.bjy.study.util.LoginUtils;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class StudentLeaveServiceImpl implements StudentLeaveService {

	@Autowired
	private StudentLeaveMapper studentLeaveMapper;
	
	@Autowired
	private StudentInfoMapper studentInfoMapper;
	
	@Autowired
	private MessageService messageService;
	
	@Autowired
	private CheckStudentService checkStudentService; 

	private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void add(StudentLeave req) throws Exception {
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		//查询学生
		StudentInfoExample example = new  StudentInfoExample();
		StudentInfoExample.Criteria cri = example.createCriteria();
		cri.andIdEqualTo(req.getStudentId());
		List<StudentInfo> list= studentInfoMapper.selectByExample(example);
		if(list == null || list.size() <1) throw new Exception("该学生信息不存在");
		req.setClassId(list.get(0).getClassId());
		req.setClassName("");
		req.setCreateTime(new Date());
		req.setGradeId(list.get(0).getGradeId());
		req.setGradeName("");
		req.setStudentName(list.get(0).getName());
		req.setStudentNo(list.get(0).getStudentNumber());
		req.setStudentPhoto(list.get(0).getPic());
		if(StringUtils.isEmpty(req.getStudentPhoto())) req.setStudentPhoto("");
		studentLeaveMapper.insert(req);
		if(req.getIsMessage() ==1){//发送短信  
			SendMessageReq message = new SendMessageReq();
			message.setMsg("【请假通知】\n请假学生："+req.getStudentName()+"\n原因:"+req.getMsg()+"\n请假时间："+sdf.format(req.getStartTime())+"至"+sdf.format(req.getEndTime()));
			message.setType(2);
			List<MessageReceiver> receivers = new ArrayList<>();
			MessageReceiver temp = new MessageReceiver();
			temp.setClassesId(req.getClassId());
			temp.setClassesName(req.getClassName());
			temp.setGreadeId(req.getGradeId());
			temp.setGreadeName(req.getGradeName());
			temp.setStudentNo(req.getStudentNo() == null?"":req.getStudentNo());
			temp.setMobile(list.get(0).getTelNumber());
			temp.setName(req.getStudentName());
			temp.setId(req.getStudentId());
			receivers.add(temp);
			message.setReceiver(receivers);
			messageService.send(message);
		}
	}

	@Override
	public List<StudentLeave> listByClassId(StudentLeave req) {
		StudentLeaveExample example = new StudentLeaveExample();
		StudentLeaveExample.Criteria cri = example.createCriteria();
		cri.andClassIdEqualTo(req.getClassId());
		cri.andStartTimeGreaterThanOrEqualTo(req.getStartTime());
		cri.andStartTimeLessThanOrEqualTo(req.getEndTime());
		if(StringUtils.isNotEmpty(req.getStudentName()))cri.andStudentNameLike("%"+req.getStudentName()+"%");
		
		StudentLeaveExample.Criteria cri2 = example.createCriteria();
		cri2.andClassIdEqualTo(req.getClassId());
		cri2.andEndTimeGreaterThanOrEqualTo(req.getStartTime());
		cri2.andStartTimeLessThanOrEqualTo(req.getEndTime());
		if(StringUtils.isNotEmpty(req.getStudentName()))cri2.andStudentNameLike("%"+req.getStudentName()+"%");
		example.or(cri2);
		
		StudentLeaveExample.Criteria cri3 = example.createCriteria();
		cri3.andClassIdEqualTo(req.getClassId());
		cri3.andStartTimeLessThanOrEqualTo(req.getStartTime());
		cri3.andEndTimeGreaterThanOrEqualTo(req.getEndTime());
		if(StringUtils.isNotEmpty(req.getStudentName()))cri3.andStudentNameLike("%"+req.getStudentName()+"%");
		example.or(cri3);
		
		example.setOrderByClause("create_time desc");
		
		int rows = studentLeaveMapper.countByExample(example);
		
		if(req.getPageDto() == null){
			req.setPageDto(new PageDto());
			req.getPageDto().setPageNum(1);
			req.getPageDto().setPageSize(100);
		}
		req.getPageDto().setCount(rows);
		example.setLimitStart((req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize());
		example.setLimitEnd(req.getPageDto().getPageSize());
		
		return studentLeaveMapper.selectByExample(example);
	}
}
