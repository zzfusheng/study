package com.bjy.study.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.dto.TemplateData;
import com.bjy.study.dto.WxMessageDto;
import com.bjy.study.model.CheckStudent;
import com.bjy.study.model.Parent;
import com.bjy.study.model.WeixinOpenid;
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
	private WeixinOpenidService weixinOpenidService;

	@Override
	public void sendStudentCheck(CheckStudent record) {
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
		if(detailList == null || detailList.size() < 1) return;
		
		List<WxMessageDto> messageDtoList = new ArrayList<>();
		for(WeixinOpenid temp : detailList){
			WxMessageDto dto = new WxMessageDto();
			dto.setTemplate_id("nrT45YlQg6mtQLQ1Ad-zNNAdqV6U0VQEhss50zxmD4w");
			dto.setTouser(temp.getOpenId());//openId
			Map<String,TemplateData> data = new HashMap<>();
			TemplateData first = new TemplateData();
			first.setColor("#173177");
			first.setValue("家长您好，您收到"+record.getStudentName()+"孩子的考勤通知");
			data.put("first", first);
			
			TemplateData keyword1 = new TemplateData();
			keyword1.setColor("#173177");
			keyword1.setValue(record.getStudentName());
			data.put("keyword1", keyword1);
			
			TemplateData keyword2 = new TemplateData();
			keyword2.setColor("#173177");
			keyword2.setValue(sdf.format(record.getCheckStart()));
			data.put("keyword2", keyword2);
			
			TemplateData remark = new TemplateData();
			remark.setColor("#173177");
			remark.setValue("如有问题请尽快联系学校老师。");
			data.put("remark", remark);
			dto.setData(data);
			
			messageDtoList.add(dto);
		}
		
		wxBusinessUtils.push(messageDtoList);
	}
}
