package com.bjy.study.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.common.Conf;
import com.bjy.study.dao.ParentMapper;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dto.TemplateData;
import com.bjy.study.dto.WxMessageDto;
import com.bjy.study.model.CheckStudent;
import com.bjy.study.model.Device;
import com.bjy.study.model.Parent;
import com.bjy.study.model.ParentExample;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.model.WeixinOpenid;
import com.bjy.study.service.MessageService;
import com.bjy.study.service.ModelMessageService;
import com.bjy.study.service.ParentService;
import com.bjy.study.service.WeixinOpenidService;
import com.bjy.study.util.WxBusinessUtils;

@Service
public class ModelMessageServiceImpl implements ModelMessageService {
	
	private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	@Autowired
	private WxBusinessUtils wxBusinessUtils;
	
	@Autowired
	private ParentService parentService;
	
	@Autowired
	private ParentMapper parentMapper;
	
	@Autowired
	private MessageService messageService;
	
	@Autowired
	private StudentInfoMapper studentMapper;
	
	@Autowired
	private WeixinOpenidService weixinOpenidService;

	@Override
	public void sendStudentCheck(CheckStudent record,Device device) {
		//获取该学生家长信息以及家长账号绑定的openId
		List<Parent> parentList = parentService.queryParentByStudentId(record.getStudentId());
		if(parentList == null || parentList.size() < 1){
			return;
		}
		//获取openId
		List<String> accountList = new ArrayList<>();
		for(Parent temp : parentList){
			accountList.add(temp.getTel());
		}
		List<WeixinOpenid> detailList = weixinOpenidService.queryByAccountList(accountList);
		if(detailList == null || detailList.size() < 1){ //未绑定微信
			//发送短信
			StudentInfo tempInfo = studentMapper.selectByPrimaryKey(record.getStudentId());
			if(tempInfo != null && StringUtils.isNotEmpty(tempInfo.getTelNumber())){
				String message = "";
				String phone="";
				if(record.getType() ==1){//进校
					//家长您好，您的孩子%s在%s%s，如有问题，请尽快联系学校及老师。"
					message = String.format(Conf.IN_OR_OUT_MESSAGE, record.getStudentName(),sdf.format(record.getCheckTime()),"进校");
				}else{//出校
					message = String.format(Conf.IN_OR_OUT_MESSAGE, record.getStudentName(),sdf.format(record.getCheckTime()),"离校");
				}
				
				for(String temp : accountList){
					if(StringUtils.isNotEmpty(temp)){
						phone = temp;
						messageService.sendCode(phone,message);
					}
				}
			}
			
			return;
		}
		
		List<WxMessageDto> messageDtoList = new ArrayList<>();
		for(WeixinOpenid temp : detailList){
			WxMessageDto dto = new WxMessageDto();
			dto.setTemplate_id("cxKSc5gokq-jcuMBz-sm0p_FUxsQdjIOT7UFCly2tRY");
			dto.setTouser(temp.getOpenId());//openId
			Map<String,TemplateData> data = new HashMap<>();
			TemplateData first = new TemplateData();
			first.setColor("#173177");
			if(device.getInOrOut().intValue() ==1)
				first.setValue("家长您好，您的孩子"+record.getStudentName()+"的进校通知");
			else
				first.setValue("家长您好，您的孩子"+record.getStudentName()+"的离校通知");
			data.put("first", first);
			
			TemplateData keyword1 = new TemplateData();
			keyword1.setColor("#173177");
			keyword1.setValue(record.getStudentName());
			data.put("keyword1", keyword1);
			
			
			TemplateData keyword2 = new TemplateData();
			keyword2.setColor("#173177");
			keyword2.setValue(sdf.format(record.getCheckTime()));
			data.put("keyword2", keyword2);
			
			TemplateData keyword3 = new TemplateData();
			keyword3.setColor("#173177");
			if(device.getInOrOut().intValue() ==1)
				keyword3.setValue("已到校");
			else
				keyword3.setValue("已离校");
			data.put("keyword3", keyword3);
			
			
			TemplateData remark = new TemplateData();
			remark.setColor("#173177");
			remark.setValue("如有问题请尽快联系学校及老师。");
			data.put("remark", remark);
			dto.setData(data);
			
			messageDtoList.add(dto);
		}
		
		wxBusinessUtils.push(messageDtoList);
	}
}
