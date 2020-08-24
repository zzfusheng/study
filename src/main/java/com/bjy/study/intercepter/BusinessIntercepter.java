package com.bjy.study.intercepter;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import com.alibaba.fastjson.JSON;
import com.bjy.study.common.Conf;
import com.bjy.study.model.User;
import com.bjy.study.util.ApiResultUtils;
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
		
		String isWx = request.getHeader("isWX");
		String teacher_wx = request.getHeader("loginWx");
		log.info("isWx:"+isWx);
		log.info("teacher_wx:"+teacher_wx);
		if("wxgzh".equals(isWx)){
			LoginUtils.setParentCurrentUser(null);
			//登录信息放入缓存并设置session
			HttpSession session = request.getSession();
			Object obj = session.getAttribute(Conf.REDIS_WX_LOGIN_KEY);
			System.out.println("session:"+obj);
			if(obj == null){
				response.setContentType("text/html;charset=utf-8");
				returnAjaxNoWXloginResponse(response);
				return false;
			}else{
				String userId = CryptoUtil.decode(obj.toString());
				LoginUtils.initParentCurrentUser(redisTemplate, String.format(Conf.WX_P_LOGIN_KEY, userId));
				if(LoginUtils.getParentCurrentUser() == null){
					response.setContentType("text/html;charset=utf-8");
					returnAjaxNoWXloginResponse(response);
					return false;
				}
				return true;
			}
		}else{
	    	 long beginTimeMillis = System.currentTimeMillis();
	         request.setAttribute("log_start_time", beginTimeMillis);
	         
	         LoginUtils.setCurrentUser(null);
	         log.info("-----------------------------------request url={}", request.getRequestURI());
	         
	         
	       //先判断cookie中是否有cookieId,有则代表记住密码，无需判断请求头中有无token直接去redis中查询用户信息
	// 		String cookieId=getTokenFromCookie(request);
	//        
	// 		if(cookieId != null){
	// 			//说明客户上次登录记住了密码，
	//			//根据cookieId在redis中查询，看是否有用户信息以及是否在有效期内
	// 			String userId = CryptoUtil.decode(cookieId);
	//			LoginUtils.initCurrentUser(redisTemplate, String.format(Conf.LOGIN_KEY, userId));
	//			if(LoginUtils.getCurrentUser() == null){
	//				response.sendRedirect(request.getContextPath().replace("study", "") + Conf.LOGIN_HTML_URL);
	//				return false;
	//			}
	//			return true;
	// 		}else{
	// 			response.sendRedirect(request.getContextPath().replace("study", "") + Conf.LOGIN_HTML_URL);
	//			return false;
	// 		}
	 		
	 		
	      //登录信息放入缓存并设置session
			HttpSession session = request.getSession();
			Object obj = session.getAttribute(Conf.REDIS_LOGIN_KEY);
			//定时接口，跳过校验
			if(request.getRequestURI().contains(".task")){
				return  true;
			}
			if(obj == null){
				response.setContentType("text/html;charset=utf-8");
	//            response.sendRedirect(Conf.LOGIN_HTML_URL);
				if(teacher_wx != null && teacher_wx.equals("1")){
					returnAjaxNoWXloginResponse(response);
				}else{
					returnAjaxNologinResponse(response);
				}
				return false;
			}else{
				String userId = CryptoUtil.decode(obj.toString());
				LoginUtils.initCurrentUser(redisTemplate, String.format(Conf.LOGIN_KEY, userId));
				if(LoginUtils.getCurrentUser() == null){
					response.setContentType("text/html;charset=utf-8");
	//				response.sendRedirect( Conf.LOGIN_HTML_URL);
					if(teacher_wx != null && teacher_wx.equals("1")){
						returnAjaxNoWXloginResponse(response);
					}else{
						returnAjaxNologinResponse(response);
					}
					return false;
				}
				return true;
			}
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
    
    
    //从request中读取cookie中存入的对应项目value
    public String getTokenFromCookie(HttpServletRequest request){
        Cookie[] cookies=request.getCookies();
        for (Cookie cookie:cookies
             ) {
            if (cookie.getName().equals(Conf.REDIS_LOGIN_KEY)){
                //说明项目中存入了该项目的用户登陆tokenID,唯一标识
                return cookie.getValue();
            }
        }
        return null;
    }
    
    /**
     * 为登陆提示，ajax返回
     * 
     * @param response
     */
    private void returnAjaxNologinResponse(HttpServletResponse response) {
        response.setStatus(401);
        response.setCharacterEncoding("UTF-8");
		response.setContentType("application/json");
		PrintWriter pWriter = null;
		Map<String,String> result = new HashMap<>();
		result.put("redirectUrl", Conf.LOGIN_HTML_URL);
		try {
			pWriter = response.getWriter();
			pWriter.write(JSON.toJSONString(ApiResultUtils.ERROR(-101, "重新登录", result, null)));
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (pWriter != null) {
				pWriter.flush();
				pWriter.close();
			}
		}
    }
    
    /**
     * 为登陆提示，ajax返回
     * 
     * @param response
     */
    private void returnAjaxNoWXloginResponse(HttpServletResponse response) {
        response.setStatus(401);
        response.setCharacterEncoding("UTF-8");
		response.setContentType("application/json");
		PrintWriter pWriter = null;
		Map<String,String> result = new HashMap<>();
		result.put("redirectUrl", Conf.WX_LOGIN_HTML_URL);
		try {
			pWriter = response.getWriter();
			pWriter.write(JSON.toJSONString(ApiResultUtils.ERROR(-101, "重新登录", result, null)));
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (pWriter != null) {
				pWriter.flush();
				pWriter.close();
			}
		}
    }
    
    
}
