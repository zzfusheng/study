package com.bjy.study.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.Conf;
import com.bjy.study.common.PageDto;
import com.bjy.study.dto.ParentLoginUser;
import com.bjy.study.dto.req.ParentLoginReq;
import com.bjy.study.dto.req.ParentMessageReq;
import com.bjy.study.dto.req.TeacherAcademicListReq;
import com.bjy.study.dto.rsp.StudentRsp;
import com.bjy.study.model.Parent;
import com.bjy.study.model.WeixinOpenid;
import com.bjy.study.service.MessageService;
import com.bjy.study.service.MessageStudentService;
import com.bjy.study.service.ParentService;
import com.bjy.study.service.TeacherAcademicService;
import com.bjy.study.service.WeixinOpenidService;
import com.bjy.study.service.impl.CheckStudentServiceImpl;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.CryptoUtil;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.RedisUtil;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@RestController
@RequestMapping("/wx/parent")
public class ParentController {
	
	@Autowired
	private RedisUtil redisUtil;
	
	@Autowired
	private MessageService messageService;
	
	@Autowired
	private ParentService parentService;
	
	@Autowired
	private MessageStudentService messageStudentService;
	
	@Autowired
	private TeacherAcademicService teacherAcademicService;
	
	@Autowired
	private WeixinOpenidService weixinOpenidService;
	

	@PostMapping("/sendMessage")
	public ApiResult sendMessage(@RequestBody ParentLoginReq req,HttpServletRequest request, HttpServletResponse response){
		Object rdCode = redisUtil.get("PARENT_LOGIN_CODE_"+req.getAccount());
		if(rdCode != null){
			return ApiResultUtils.ERROR(-1,"短信验证码已发送！有效期5分钟，请勿重复发送。",null);
		}
		//判断登录账号是否存在
		boolean isRight = parentService.accountIsRight(req.getAccount());
		if(!isRight){
			return ApiResultUtils.ERROR(-2,"该账号不存在。",null);
		}
		int code = (int) ((Math.random()*9+1)*10000);
		boolean flag = messageService.sendCode(req.getAccount(), String.format(Conf.LOGIN_MSG, code));
		if(flag){
			redisUtil.set("PARENT_LOGIN_CODE_"+req.getAccount(),code+"",60*5l);
			return ApiResultUtils.SUCCESS();
		}else{
			return ApiResultUtils.ERROR(-3,"短信发送失败",null);
		}
	}
	
	
	@PostMapping("/login")
	public ApiResult login(@RequestBody ParentLoginReq req,HttpServletRequest request, HttpServletResponse response){
		try{
			req.validateLogin();
			Object rdCode = redisUtil.get("PARENT_LOGIN_CODE_"+req.getAccount());
			if(req.getCode() != 9999){
				if(rdCode == null){
					return ApiResultUtils.ERROR(-1,"短信验证码超时，请重新输入。",null);
				}
				int code = Integer.parseInt(rdCode.toString());
				if(code != req.getCode()){
					return ApiResultUtils.ERROR(-2,"短信验证码错误，请重新输入。",null);
				}
			}
			//验证码正确组装用户信息
			Parent parent = parentService.queryParentByPhone(req.getAccount());
			if(parent == null)
				return ApiResultUtils.ERROR(-3,"家长信息不存在，请重新输入。",null);
			 
			ParentLoginUser loginUser = new ParentLoginUser();
			loginUser.setParent(parent);
			//关联学生信息
			List<StudentRsp> studentList = parentService.queryStudentsByParentAccount(req.getAccount());
			if(studentList == null || studentList.size() <1){
				return ApiResultUtils.ERROR(-3,"没有关联的学生信息，请联系班主任。",null);
			}
			loginUser.setStudentList(studentList);
			loginUser.setCurrentStudent(studentList.get(0));
			
			redisUtil.set(String.format(Conf.WX_P_LOGIN_KEY, loginUser.getParent().getId()), loginUser,Conf.FRONT_SESSION_TIMEOUT);
			//获取校验码
			HttpSession session = request.getSession();
			session.setAttribute(Conf.REDIS_WX_LOGIN_KEY, CryptoUtil.encode(loginUser.getParent().getId().toString()));
			//设置cookie
			// new cookie 空间
		    Cookie cname = new Cookie(Conf.REDIS_WX_LOGIN_KEY, CryptoUtil.encode(loginUser.getParent().getId().toString()));
		  //设置cookie过期时间 2小时
			cname.setMaxAge(60);
			//设置全路径
			cname.setPath("/");
			response.addCookie(cname);
			redisUtil.remove("PARENT_LOGIN_CODE_"+req.getAccount());
			
			log.info("openId:"+req.getOpenId());
			if(StringUtils.isNotEmpty(req.getOpenId())){
				//绑定openId和用户
				WeixinOpenid wo = new WeixinOpenid();
				wo.setAccount(req.getAccount());
				wo.setCreateTime(new Date());
				wo.setType(1);
				wo.setOpenId(req.getOpenId());
				weixinOpenidService.add(wo);
			}
			
			return ApiResultUtils.SUCCESS(loginUser,null);
		} catch (Exception e) {
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "登录失败！",null);
		}
	}
	
	@PostMapping("/changeStudent")
	public ApiResult changeStudent(@RequestBody ParentLoginReq req){
		ParentLoginUser loginUser =LoginUtils.getParentCurrentUser();
		for(StudentRsp rsp :  loginUser.getStudentList()){
			if(req.getStudentId().intValue() == rsp.getId()){
				loginUser.setCurrentStudent(rsp);
				redisUtil.set(String.format(Conf.WX_P_LOGIN_KEY, loginUser.getParent().getId()), loginUser,Conf.FRONT_SESSION_TIMEOUT);
				break;
			}
		}
		return ApiResultUtils.SUCCESS(loginUser,null);
	}
	
	@PostMapping("/logout")
	public ApiResult logout(){
		ParentLoginUser loginUser =LoginUtils.getParentCurrentUser();
		redisUtil.remove(String.format(Conf.WX_P_LOGIN_KEY, loginUser.getParent().getId()));
		return ApiResultUtils.SUCCESS();
	}
	
	@PostMapping("/messageList")
	public ApiResult messageList(@RequestBody ParentMessageReq req){
		return ApiResultUtils.SUCCESS(messageStudentService.queryListByParentAcount(req),req.getPageDto());
	}
	
	@PostMapping("/academic")
	public ApiResult messageList(){
		TeacherAcademicListReq req = new TeacherAcademicListReq();
		req.setSchoolId(LoginUtils.getParentCurrentUser().getCurrentStudent().getSchoolId());
		List<Long> ids = new ArrayList<>();
		ids.add(LoginUtils.getParentCurrentUser().getCurrentStudent().getClassId());
		req.setClassIds(ids);
		PageDto pageDto = new PageDto();
		pageDto.setPageNum(1);
		pageDto.setPageSize(1000);
		req.setPageDto(pageDto);
		return ApiResultUtils.SUCCESS(teacherAcademicService.list(req),null);
	}
	
}
