package com.bjy.study.controller;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.Conf;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.dto.req.MessageLogin;
import com.bjy.study.model.User;
import com.bjy.study.service.MenuService;
import com.bjy.study.service.MessageService;
import com.bjy.study.service.UserService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.CryptoUtil;
import com.bjy.study.util.RedisUtil;


@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	private UserService userService;
	
	@Autowired
	private MenuService menuService;
	
	@Autowired
	private MessageService messageService;
	
	@Autowired
	private RedisUtil redisUtil;
	
	@PostMapping("/regist")
	public ApiResult regist(@RequestBody User user){
		try {
			return userService.regist(user);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			String msg = "注册失败";
			if(!StringUtils.isEmpty(e.getMessage())) msg = e.getMessage();
			return ApiResultUtils.ERROR(-1, msg,null);
		}
	}
	
	@PostMapping("/login")
	public ApiResult login(@RequestBody User user,HttpServletRequest request, HttpServletResponse response){
		user.validateLogin();
		try {
			User qryUser = userService.queryUserByAccount(user.getAccount());
			if(qryUser == null) return ApiResultUtils.ERROR(1001002, "用户账号不存在！",null);
			//判断密码
			if(!CryptoUtil.decode(qryUser.getPassword()).equals(CryptoUtil.decode(user.getPassword()))){
				return ApiResultUtils.ERROR(1001003, "密码错误！",null);
			}
			BaseLoginUser loginUser = initLoginUser(qryUser);
			
			
			//登录信息放入缓存并设置session
			HttpSession session = request.getSession();
			redisUtil.set(String.format(Conf.LOGIN_KEY, loginUser.getId()), loginUser,Conf.FRONT_SESSION_TIMEOUT);//有效期1小时
			session.setAttribute(Conf.REDIS_LOGIN_KEY, CryptoUtil.encode(loginUser.getId().toString()));
			//设置cookie
			// new cookie 空间
		    Cookie cname = new Cookie(Conf.REDIS_LOGIN_KEY, CryptoUtil.encode(loginUser.getId().toString()));
		  //设置cookie过期时间 2小时
			cname.setMaxAge(60);
			//设置全路径
			cname.setPath("/");
			response.addCookie(cname);
			return ApiResultUtils.SUCCESS(loginUser,null);
		} catch (Exception e) {
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "登录失败！",null);
		}
	}
	
	/**
	 * 短信登录--发送短信
	 * @param loginMsg
	 * @param request
	 * @param response
	 * @return
	 */
	@PostMapping("/sendMessage")
	public ApiResult sendMessage(@RequestBody MessageLogin loginMsg,HttpServletRequest request, HttpServletResponse response){
		loginMsg.validateSendMsg();
		
		Object rdCode = redisUtil.get("LOGIN_CODE_"+loginMsg.getPhone());
		if(rdCode != null){
			return ApiResultUtils.ERROR(-2,"短信验证码已发送！有效期5分钟，请勿重复发送。",null);
		}
		int code = (int) ((Math.random()*9+1)*10000);
		boolean flag = messageService.sendCode(loginMsg.getPhone(), String.format(Conf.LOGIN_MSG, code));
		if(flag){
			redisUtil.set("LOGIN_CODE_"+loginMsg.getPhone(),code+"",60*5l);
			return ApiResultUtils.SUCCESS();
		}else{
			return ApiResultUtils.ERROR(-1,"短信发送失败",null);
		}
	}
	
	@PostMapping("/loginMessage")
	public ApiResult messageLogin(@RequestBody MessageLogin loginMsg,HttpServletRequest request, HttpServletResponse response){
		try {
			loginMsg.validateLogin();
			Object rdCode = redisUtil.get("LOGIN_CODE_"+loginMsg.getPhone());
			if(rdCode == null){
				return ApiResultUtils.ERROR(-2,"验证码超时，请重新发送！",null);
			}
			if(!rdCode.toString().equals(loginMsg.getMessage())){
				return ApiResultUtils.ERROR(-3,"验证码错误，请重新输入！",null);
			}
			User qryUser = userService.queryUserByAccount(loginMsg.getPhone());
			if(qryUser == null) return ApiResultUtils.ERROR(1001002, "用户账号不存在！",null);
			
			BaseLoginUser loginUser = initLoginUser(qryUser);
			//登录信息放入缓存并设置session
			HttpSession session = request.getSession();
			redisUtil.set(String.format(Conf.LOGIN_KEY, qryUser.getId()), loginUser,Conf.FRONT_SESSION_TIMEOUT);//有效期1小时
			session.setAttribute(Conf.REDIS_LOGIN_KEY, CryptoUtil.encode(loginUser.getId().toString()));
			//设置cookie
			// new cookie 空间
		    Cookie cname = new Cookie(Conf.REDIS_LOGIN_KEY, CryptoUtil.encode(loginUser.getId().toString()));
		  //设置cookie过期时间 2小时
			cname.setMaxAge(60);
			//设置全路径
			cname.setPath("/");
			response.addCookie(cname);
			return ApiResultUtils.SUCCESS(loginUser,null);
		} catch (Exception e) {
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "登录失败！",null);
		}
	}
	
	
	@PostMapping("/queryUsers")
	public ApiResult queryUsers(){
		try {
			return ApiResultUtils.SUCCESS(userService.queryUsers(),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			String msg = "查询失败";
			if(!StringUtils.isEmpty(e.getMessage())) msg = e.getMessage();
			return ApiResultUtils.ERROR(-1, msg,null);
		}
	}
	

	private BaseLoginUser initLoginUser(User qryUser) {
		//登录成功 构建用户信息
		BaseLoginUser loginUser = new BaseLoginUser();
		loginUser.setId(qryUser.getId());
		loginUser.setSchoolId(qryUser.getSchoolId());
		loginUser.setAccount(qryUser.getAccount());
		loginUser.setName(qryUser.getName());
		loginUser.setRoleId(qryUser.getRoleId());
		loginUser.setRoleName(qryUser.getRoleName());
		//用户菜单
		menuService.queryUserMenu(loginUser);
		
		//数据权限 班级 
		loginUser.setGradeClassList(userService.queryClassIds(loginUser.getId()));
		return loginUser;
	}
}
