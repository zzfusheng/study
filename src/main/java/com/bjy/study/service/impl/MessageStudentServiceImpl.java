package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.bjy.study.common.PageDto;
import com.bjy.study.dao.ClassesMapper;
import com.bjy.study.dao.GradeMapper;
import com.bjy.study.dao.MessageStudentMapper;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.dto.req.MessageReceiver;
import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.ParentMessageReq;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.dto.req.UserMessageReq;
import com.bjy.study.model.Classes;
import com.bjy.study.model.Grade;
import com.bjy.study.model.MessageStudent;
import com.bjy.study.model.MessageStudentExample;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.model.StudentInfoExample;
import com.bjy.study.service.MessageStudentService;
import com.bjy.study.util.LoginUtils;

@Service
public class MessageStudentServiceImpl implements MessageStudentService {

	@Autowired
	private MessageStudentMapper messageStudentMapper;

	@Autowired
	private ClassesMapper classesMapper;
	
	@Autowired
	private GradeMapper gradeMapper;
	
	@Autowired
	private StudentInfoMapper studentInfoMapper;

	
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

	@Override
	public List<MessageStudent> list(MessageReq req) {
		MessageStudentExample example = new MessageStudentExample();
		MessageStudentExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		if(req.getGradeId() != null) cri.andGradeIdEqualTo(req.getGradeId());
		if(req.getClassId() != null) cri.andClassesIdEqualTo(req.getClassId());
		if(StringUtils.isNotEmpty(req.getStudentName())) {
			cri.andUserNameLikeOr(req.getStudentName());
		}
		if(!CollectionUtils.isEmpty(req.getClassList())){
			cri.andClassesIdIn(req.getClassList());
		}
		if(null!=req.getBeginTime()){
			cri.andSendTimeGreaterThanOrEqualTo(req.getBeginTime());

		}
		if(null!=req.getEndTime()){
			cri.andSendTimeLessThanOrEqualTo(req.getEndTime());
		}
		int count = messageStudentMapper.countByExample(example);
		if(req.getPageDto() == null) req.setPageDto( new PageDto());
		req.getPageDto().setCount(count);
		example.setLimitStart((req.getPageDto().getPageNum() -1) * req.getPageDto().getPageSize());
		example.setLimitEnd(req.getPageDto().getPageSize());
		example.setOrderByClause(" send_time desc ");
		List<MessageStudent> list = messageStudentMapper.selectByExample(example);
		if(!CollectionUtils.isEmpty(list)){
			for(MessageStudent info:list){
				info.setPhone(info.getPhone().substring(0,3)+"****"+info.getPhone().substring(7, info.getPhone().length()));
				Classes classes = classesMapper.selectByPrimaryKey(info.getClassesId());
				if(null!=classes){
					info.setClassesName(classes.getClassName());
				}else {
					info.setClassesName("");
				}
				Grade grade = gradeMapper.selectByPrimaryKey(info.getGradeId());
				if(null != grade){
					info.setGradeName(grade.getGradeName());
				}else{
					info.setGradeName("");
				}
			}
		}
		return list;
	}

	@Override
	public List<MessageStudent> queryListByParentAcount(ParentMessageReq req) {
		MessageStudentExample example = new MessageStudentExample();
		MessageStudentExample.Criteria cri = example.createCriteria();
//		cri.andPhoneEqualTo(LoginUtils.getParentCurrentUser().getParent().getTel());
		cri.andStudentIdEqualTo(LoginUtils.getParentCurrentUser().getCurrentStudent().getId());
		if(StringUtils.isNotEmpty(req.getMessage()))cri.andMsgLike("%"+req.getMessage()+"%");
		example.setOrderByClause("send_time desc");
		
		//查询数据总数
        int rowNum = messageStudentMapper.countByExample(example);
        if(req.getPageDto() == null) req.setPageDto(new PageDto());
        int beginNum = (req.getPageDto().getPageNum() - 1) * (req.getPageDto().getPageSize());
        int pageSize = req.getPageDto().getPageSize();
        example.setLimitStart(beginNum);
        example.setLimitEnd(pageSize);
		
		List<MessageStudent> result = messageStudentMapper.selectByExample(example);
		PageDto pageDto = req.getPageDto();
        pageDto.setCount(rowNum);
        pageDto.setCurPageCount(result == null ? 0 : result.size());
		return result;
	}

	@Override
	public List<MessageStudent> userMessageList(UserMessageReq req) {
		MessageStudentExample example = new MessageStudentExample();
		MessageStudentExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		cri.andUserIdEqualTo(LoginUtils.getCurrentUser().getId());
		if(StringUtils.isNotEmpty(req.getMessage())) cri.andMsgLike("%"+req.getMessage()+"%");
		int count = messageStudentMapper.countByExample(example);
		if(req.getPageDto() == null) req.setPageDto( new PageDto());
		req.getPageDto().setCount(count);
		example.setLimitStart((req.getPageDto().getPageNum() -1) * req.getPageDto().getPageSize());
		example.setLimitEnd(req.getPageDto().getPageSize());
		example.setOrderByClause(" send_time desc ");
		List<MessageStudent> list = messageStudentMapper.selectByExample(example);
		
		List<Long> ids = new ArrayList<>();
		if(!CollectionUtils.isEmpty(list)){
			for(MessageStudent info:list){
				info.setPhone(info.getPhone().substring(0,3)+"****"+info.getPhone().substring(7, info.getPhone().length()));
				Classes classes = classesMapper.selectByPrimaryKey(info.getClassesId());
				if(null!=classes){
					info.setClassesName(classes.getClassName());
				}else {
					info.setClassesName("未知班级");
				}
				ids.add(info.getStudentId());
			}
		}
		if(ids.size() > 0){
			StudentInfoExample stuExample = new StudentInfoExample();
			StudentInfoExample.Criteria stuCri = stuExample.createCriteria();
			stuCri.andIdIn(ids);
			List<StudentInfo> stuList = studentInfoMapper.selectByExample(stuExample);
			Map<Long,StudentInfo> mapStu = stuList.stream().collect(Collectors.toMap(e -> e.getId(),e -> e));
			for(MessageStudent info:list){
				StudentInfo temp = mapStu.get(info.getStudentId());
				if(temp != null) info.setPhoto(temp.getPic());
			}
		}
		req.getPageDto().setCurPageCount(list.size());
		return list;
	}

}
