package com.bjy.study.service.impl;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.ClientProtocolException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import com.alibaba.fastjson.JSONObject;
import com.bjy.study.dto.req.MessageReceiver;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.service.MessageService;
import com.bjy.study.service.MessageStudentService;
import com.bjy.study.service.MessageTeacherService;
import com.bjy.study.util.HttpClientUtil;

@Service
@PropertySource("classpath:config/sms.properties")
public class MessageServiceImpl implements MessageService {
	
	@Autowired
	private MessageStudentService messageStudentService;
	
	@Autowired
	private MessageTeacherService messageTeacherService;
	
	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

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
	
	private static String signName="百家云学情";
	
	@Override
	public boolean send(SendMessageReq req) {
		if(req.getType() == 0){
			return false;
		}
		List<String> mobilesList = new ArrayList<>();
		for(MessageReceiver receiver : req.getReceiver()){
			mobilesList.add(receiver.getMobile());
		}
		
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
		map.put("msg", req.getMsg());
		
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
			result = HttpClientUtil.post(url, map);
			JSONObject json = JSONObject.parseObject(result);
			if(json != null){
				int code = json.getInteger("code");
				if(code == 200){
					//成功
					if(req.getType() == 1){//1 教师短信  
						this.messageTeacherService.log(req);
					}
					if(req.getType() == 2){//2 学生短信
						messageStudentService.log(req);
					}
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


}
