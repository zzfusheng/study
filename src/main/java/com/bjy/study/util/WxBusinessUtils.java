package com.bjy.study.util;

import java.io.IOException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.ClientProtocolException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.bjy.study.dto.WxMessageDto;

import lombok.extern.slf4j.Slf4j;

/**
 * 微信公众号接口
 * @author wanghuan
 *
 */
@Slf4j
@Service
@PropertySource(value = {"classpath:application.properties"})
public class WxBusinessUtils {

	
	@Value("${wx.appKey}")
    private String appId;

	@Value("${wx.AppSecret}")
    private String secret;
	
	@Autowired
	private RedisUtil redisUtil;
	
	// 获取token
    private String getAccessToken() {
        //从redis获取ACCESS_TOKEN
        Object access_token = redisUtil.get("ACCESS_TOKEN");
        if (access_token != null) {
            return access_token.toString();
        }
        String grant_type = "client_credential";// 获取access_token填写client_credential
        // 这个url链接地址和参数皆不能变
        String url = "https://api.weixin.qq.com/cgi-bin/token?grant_type=" + grant_type + "&appid=" + appId + "&secret="
                + secret; // 访问链接
        try {
        	String result = HttpClientUtil.get(url);
            if(StringUtils.isEmpty(result)) return null;
            JSONObject jsonObject = JSONObject.parseObject(result);
            Object obj = jsonObject.get("errcode");
            if(obj != null) throw new Exception("token获取失败:"+obj.toString());
            access_token = jsonObject.getString("access_token");
            redisUtil.set("ACCESS_TOKEN", access_token, 60*60l);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return access_token.toString();
    }
    
    public String getOpenIdByCode(String code){
    	//地址
    	String url="https://api.weixin.qq.com/sns/oauth2/access_token?appid="+appId+"&secret="+secret+"&code="+code+"&grant_type=authorization_code";
    	try {
			String result = HttpClientUtil.get(url);
			if(StringUtils.isEmpty(result)) return null;
            JSONObject jsonObject = JSONObject.parseObject(result);
            Object obj = jsonObject.get("errcode");
            if(obj != null) throw new Exception("openId获取失败:"+obj.toString());
            String openId = jsonObject.getString("openid");
            String access_token = jsonObject.getString("access_token");
            long expireTime = jsonObject.getLong("expires_in");
            redisUtil.set("ACCESS_TOKEN", access_token, expireTime);
            return openId;
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return null;
		}
    }
    
    
    public boolean push(List<WxMessageDto> messageDtoList) {
        try {
        	String access_token = getAccessToken();
            for (WxMessageDto dto : messageDtoList) {
                String url = "https://api.weixin.qq.com/cgi-bin/message/template/send?access_token=" + access_token;
                String paramStr = JSONObject.toJSON(dto).toString();
                String result = HttpClientUtil.postJson(url, paramStr);
                JSONObject jsonObject = JSONObject.parseObject(result);
                Object obj = jsonObject.get("errcode");
                if(obj != null && !"0".equals(obj.toString())){
                	redisUtil.remove("ACCESS_TOKEN");
                	access_token = getAccessToken();
                	String urlre = "https://api.weixin.qq.com/cgi-bin/message/template/send?access_token=" + access_token;
                    String resultRe = HttpClientUtil.postJson(urlre, paramStr);
                    log.info(resultRe);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }
    
    
    public String getJsapiTicket(){
    	//从redis获取
        Object jsapi_ticket = redisUtil.get("JsapiTicket");
        if (jsapi_ticket != null) {
            return jsapi_ticket.toString();
        }
        try {
			String access_token = getAccessToken();
			String url ="https://api.weixin.qq.com/cgi-bin/ticket/getticket?access_token="+access_token+"&type=jsapi";
			String result = HttpClientUtil.get(url);
            JSONObject jsonObject = JSONObject.parseObject(result);
            Object obj = jsonObject.get("errcode");
            if("0".equals(obj.toString())){
            	redisUtil.set("JsapiTicket", jsonObject.getString("ticket"), 60*60l);
            	return jsonObject.getString("ticket");
            }else{
            	redisUtil.remove("ACCESS_TOKEN");
            	access_token = getAccessToken();
            	url ="https://api.weixin.qq.com/cgi-bin/ticket/getticket?access_token="+access_token+"&type=jsapi";
            	result = HttpClientUtil.get(url);
            	jsonObject = JSONObject.parseObject(result);
            	obj = jsonObject.get("errcode");
            	if("0".equals(obj.toString())){
            		redisUtil.set("JsapiTicket", jsonObject.getString("ticket"), 60*60l);
                	return jsonObject.getString("ticket");
            	}else{
            		log.info("获取JsapiTicket失败");
            		return null;
            	}
            }
		} catch (Exception e) {
			e.printStackTrace();
			log.info("获取JsapiTicket报错");
    		return null;
		}
    }
    
}
