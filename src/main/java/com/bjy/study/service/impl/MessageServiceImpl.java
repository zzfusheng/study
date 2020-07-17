package com.bjy.study.service.impl;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.bjy.study.dto.req.*;
import com.bjy.study.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.ClientProtocolException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import com.alibaba.fastjson.JSONObject;
import com.bjy.study.model.MessageStudent;
import com.bjy.study.model.MessageSystem;
import com.bjy.study.util.HttpClientUtil;
import com.bjy.study.util.LoginUtils;

@Service
@PropertySource("classpath:config/sms.properties")
@Slf4j
public class MessageServiceImpl implements MessageService {
	
	@Autowired
	private MessageStudentService messageStudentService;
	
	@Autowired
	private MessageTeacherService messageTeacherService;
	@Autowired
	private MessageBehaviorService messageBehaviorService;
	
	@Autowired
	private MessageSystemService messageSystemService;
	@Autowired
	private MessageExamService messageExamService;
	
	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	@Value("${sms.url}")
	private String url;
	@Value("${sms.method}")
	private String method;
	@Value("${sms.partner_id}")
	private String partner_id;
	@Value("${sms.version}")
	private String version;
	@Value("${sms.partner_key}")
	private String partner_key;
	
	private static String signName="百家云学勤";
	
	@Override
	public boolean send(SendMessageReq req) {
		if(req.getType() == 0){
			return false;
		}
		List<String> mobilesList = new ArrayList<>();
		for(MessageReceiver receiver : req.getReceiver()){
			mobilesList.add(receiver.getMobile());
		}
		
		if(send(req.getMsg(), mobilesList)){
			//成功
			if(req.getType() == 1){//1 教师短信  
				this.messageTeacherService.log(req);
			}
			if(req.getType() == 2){//2 学生短信
				messageStudentService.log(req);
			}
			if(req.getType() == 3){//操行
				messageBehaviorService.log(req);
			}
			return true;
		}else{
			return false;
		}
		
	}

	/**
	 * 
	 * @param msg  短息内容 
	 * @param mobilesList 发送的号码
 	 * @return
	 */
	private boolean send(String msg, List<String> mobilesList) {
		String mobiles = StringUtils.join(mobilesList ,",");
		//按key升序排序
		Map<String, String> map = new TreeMap<>();
		map.put("partner_id", this.partner_id);
		map.put("method", this.method);
		map.put("version", this.version);
		map.put("time", sdf.format(new Date()));
		int randomNum=(int)(Math.random()*900)+100;
		String task_id = System.currentTimeMillis() +""+randomNum;
		map.put("task_id", task_id);
		map.put("mobile", mobiles);
		map.put("signName", signName);
		map.put("msg", msg);
		
		//生成sign
		Iterator iterator = map.keySet().iterator();
		StringBuffer strBuff = new StringBuffer();
		while (iterator.hasNext()) {
            String k = (String) iterator.next();
            strBuff.append(k+"="+map.get(k)+"&");
        }
		strBuff.append("partner_key="+partner_key);
		String sign = DigestUtils.md5DigestAsHex(strBuff.toString().getBytes());
		map.put("sign", sign);
		//接口请求
		String result;
		try {
			System.out.println(map);
			result = HttpClientUtil.post(url, map);
			JSONObject json = JSONObject.parseObject(result);
			if(json != null){
				int code = json.getInteger("code");
				if(code == 200){
					return true;
				}else{//失败
					return false;
				}
			}else{//失败
				return false;
			}
		} catch (ClientProtocolException e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return false;
		} catch (IOException e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean sendCode(String phone,String msg) {
		if(StringUtils.isEmpty(phone) || StringUtils.isEmpty(msg)) return false;
		List<String> mobiles = new ArrayList<>();
		mobiles.add(phone);
		if(send(msg,mobiles)){
			//日志记录
			MessageSystem ms = new MessageSystem();
			ms.setMsg(msg);
			ms.setReceiverPhone(phone);
			ms.setSendDate(new Date());
			if(LoginUtils.getCurrentUser() != null){
				ms.setUserId(LoginUtils.getCurrentUser().getId());
				ms.setUserName(LoginUtils.getCurrentUser().getName());
				ms.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
			}
			messageSystemService.log(ms);
			return true;
		}else{
			return false;
		}
		
	}

	@Override
	public Object list(MessageReq req) throws Exception {
		if(req.getType() ==1 ){//教师短信
			return messageTeacherService.list(req);
		}
		if(req.getType() ==2){// 学生短信
			return messageStudentService.list(req);
		}
		if(req.getType()==3){//操行
			return  messageBehaviorService.list(req);
		}
		if(req.getType()==4){//成绩
			return  messageExamService.list(req);
		}
		return null;
	}

	/**
	 * 操行、考试发送
	 * @param sendList
	 */
	@Override
	public void sendList(List<SendMessageReq> sendList) {
		for(SendMessageReq req:sendList){
			send(req);
		}

	}

	@Override
	public boolean sendExamMessageList(List<SendExamMessageReq> sendList) {
		for(SendExamMessageReq req:sendList){
			if(req.getType() == 0){
				return false;
			}
			List<String> mobilesList = new ArrayList<>();
			for(MessageReceiver receiver : req.getReceiver()){
				mobilesList.add(receiver.getMobile());
			}
			if(send(req.getMsg(), mobilesList)){
				//成功
				messageExamService.log(req);
				//return true;
			}else{
				log.info("成绩短信发送失败，"+JSONObject.toJSONString(req));
			}

		}
		return  true;
	}

	@Override
	public List<MessageStudent> userMessageList(UserMessageReq req) {
		return messageStudentService.userMessageList(req);
	}



}
