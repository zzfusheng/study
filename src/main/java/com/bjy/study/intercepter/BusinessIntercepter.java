package com.bjy.study.intercepter;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import com.bjy.study.common.Conf;
import com.bjy.study.model.User;
import com.bjy.study.util.CryptoUtil;
import com.bjy.study.util.LoginUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class BusinessIntercepter  extends HandlerInterceptorAdapter{

	@Resource
    private RedisTemplate<String, Object> redisTemplate;
	
	
	@Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
        throws Exception {
    	 long beginTimeMillis = System.currentTimeMillis();
         request.setAttribute("log_start_time", beginTimeMillis);
         
         LoginUtils.setCurrentUser(null);
         log.info("-----------------------------------request url={}", request.getRequestURI());
         
       //登录信息放入缓存并设置session
		HttpSession session = request.getSession();
		Object obj = session.getAttribute(Conf.REDIS_LOGIN_KEY);
		if(obj == null){
            response.sendRedirect(request.getContextPath() + Conf.LOGIN_HTML_URL);
			return false;
		}else{
			String userId = CryptoUtil.decode(obj.toString());
			LoginUtils.initCurrentUser(redisTemplate, String.format(Conf.LOGIN_KEY, userId));
			if(LoginUtils.getCurrentUser() == null){
				response.sendRedirect(request.getContextPath() + Conf.LOGIN_HTML_URL);
				return false;
			}
			return true;
		}
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
        ModelAndView modelAndView) throws Exception {
        super.postHandle(request, response, handler, modelAndView);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
        throws Exception {
    	long logEndMillis = System.currentTimeMillis();
    	if(request.getAttribute("log_start_time") != null){
    		long logStartMillis = (long) request.getAttribute("log_start_time");
    		log.info( request.getRequestURI() +" 接口耗时 {}", logEndMillis - logStartMillis);
    	}
    	 LoginUtils.setCurrentUser(null);
        super.afterCompletion(request, response, handler, ex);
    }
}
