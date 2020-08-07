package com.bjy.study.common;

public class Conf {

	public static final String LOGIN_KEY = "STUDY_LOGIN_KEY_%s";
	
	public static final String WX_P_LOGIN_KEY = "P_STUDY_WXLOGIN_KEY_%s";
	
	public static final String REDIS_WX_LOGIN_KEY = "_const_bjy_jsession_parentid_";

    public static final long FRONT_SESSION_TIMEOUT =2*60*60l;// 两个小时
    
    public static final String REDIS_LOGIN_KEY = "_const_bjy_jsession_id_";
    
    public static final String LOGIN_HTML_URL="http://xueqin.baijiayun.com/login";
    
    public static final String WX_LOGIN_HTML_URL="http://xueqin.baijiayun.com/app/dist/index.html";
	
    //短信登录话术
    public static final String LOGIN_MSG="动态密码：%s，用途：密码登录，切勿泄露！有效时间5分钟！";
    
    public static final String  UPDATE_MSG="动态密码：%s，用途：忘记密码，切勿泄露！有效时间5分钟！";
    
    public static final String  REGIST_MSG="账号密码：%s，用途：新用户创建，切勿泄露！";
    
    public static final String  IN_OR_OUT_MESSAGE="家长您好，您的孩子%s在%s%s，如有问题，请尽快联系学校及老师。";
    
}
