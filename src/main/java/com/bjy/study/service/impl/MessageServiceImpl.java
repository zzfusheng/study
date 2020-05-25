package com.bjy.study.service.impl;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.ClientProtocolException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.service.MessageService;
import com.bjy.study.util.HttpClientUtil;

@Service
@PropertySource("classpath:config/sms.properties")
public class MessageServiceImpl implements MessageService {
	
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
	
	private static String signName="短信签名";
	
	@Override
	@Async
	public void send(SendMessageReq req) {
		String mobiles = StringUtils.join(req.getMobiles() ,",");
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
		System.out.println(strBuff.toString());
		String sign = DigestUtils.md5Hex(strBuff.toString());
		System.out.println(sign);
		map.put("sign", sign);
		//接口请求
		System.out.println(JSONObject.toJSONString(map));
		String result;
		try {
			result = HttpClientUtil.post(url, map);
			System.out.println(result);
		} catch (ClientProtocolException e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
		} catch (IOException e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
		}
	}

}
