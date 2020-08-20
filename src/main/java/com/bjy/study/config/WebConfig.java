package com.bjy.study.config;

import com.bjy.study.intercepter.BusinessIntercepter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;
import org.springframework.web.servlet.handler.MappedInterceptor;

@Configuration
public class WebConfig extends WebMvcConfigurerAdapter {

	@Autowired
    private BusinessIntercepter businessIntercepter;
	
    
    @Bean
    public MappedInterceptor getBusinessIntercepter() {
        return new MappedInterceptor(new String[] {"/**/*"}, new String[] {
        		"/**/*.m",
        		"/user/login",
        		"/user/sendMessage",
        		"/user/loginMessage",
        		"/user/imgCode",
        		"/user/pwdUpdate",
        		"/user/open_account",
        		"/camera/register",
        		"/camera/keepalive",
        		"/camera/captureinfo",
        		"/camera/getRedisDeviceList",
        		"/wx/parent/login",
        		"/wx/parent/sendMessage",
        		"/wx/business/code",
        		"/wx/business/getOpenId",
        		"/wx/wxpay/notifyUrl"}, businessIntercepter);
    }
}
