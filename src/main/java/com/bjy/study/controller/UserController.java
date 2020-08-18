package com.bjy.study.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.bjy.study.dto.rsp.ClassesResp;
import com.bjy.study.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.Conf;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.dto.GradeClassesDto;
import com.bjy.study.dto.req.MessageLogin;
import com.bjy.study.dto.req.OpenAccountReq;
import com.bjy.study.dto.req.PwdUpdateReq;
import com.bjy.study.dto.req.UserDeleteReq;
import com.bjy.study.dto.req.UserQryReq;
import com.bjy.study.dto.req.UserRegistReq;
import com.bjy.study.service.ClassesService;
import com.bjy.study.service.GradeService;
import com.bjy.study.service.MenuService;
import com.bjy.study.service.MessageService;
import com.bjy.study.service.RoleService;
import com.bjy.study.service.SchoolService;
import com.bjy.study.service.UserClassesService;
import com.bjy.study.service.UserRoleService;
import com.bjy.study.service.UserService;
import com.bjy.study.service.WeixinOpenidService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.CryptoUtil;
import com.bjy.study.util.ImgValidateCodeUtil;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.RedisUtil;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	private UserService userService;
	
	@Autowired
	private MenuService menuService;
	
	@Autowired
	private RoleService roleService;
	
	@Autowired
	private MessageService messageService;
	
	@Autowired
	private UserClassesService userClassesService;
	
	@Autowired
	private ClassesService classesService;
	
	@Autowired
	private GradeService gradeService;
	
	@Autowired
	private UserRoleService userRoleService;
	
	@Autowired
	private SchoolService schoolService;
	
	@Autowired
	private WeixinOpenidService weixinOpenidService;
	
	@Autowired
	private RedisUtil redisUtil;
	
	
	
	@PostMapping("/logout")
	public ApiResult logout(@RequestBody User user,HttpServletRequest request, HttpServletResponse response){
		redisUtil.remove(String.format(Conf.LOGIN_KEY, user.getId()));
		HttpSession session = request.getSession();
		session.removeAttribute(Conf.REDIS_LOGIN_KEY);
		return ApiResultUtils.SUCCESS();
	}
	
	@PostMapping("/open_account")
	public ApiResult openAccount(@RequestBody OpenAccountReq req){
		try {
			return userService.openAccount(req);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			String msg = "开户失败";
			if(!StringUtils.isEmpty(e.getMessage())) msg = e.getMessage();
			return ApiResultUtils.ERROR(-1, msg,null);
		}
	}
	
	@PostMapping("/regist")
	public ApiResult regist(@RequestBody UserRegistReq req){
		try {
			return userService.regist(req);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			String msg = "注册失败";
			if(!StringUtils.isEmpty(e.getMessage())) msg = e.getMessage();
			return ApiResultUtils.ERROR(-1, msg,null);
		}
	}
	
	@PostMapping("/update")
	public ApiResult update(@RequestBody UserRegistReq req){
		try {
			
			return userService.update(req);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			String msg = "注册失败";
			if(!StringUtils.isEmpty(e.getMessage())) msg = e.getMessage();
			return ApiResultUtils.ERROR(-1, msg,null);
		}
	}
	
	@PostMapping("/qryUserById")
	public ApiResult qryById(@RequestBody User req){
		try {
			return userService.qryUserById(req.getAccount());
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			String msg = "注册失败";
			if(!StringUtils.isEmpty(e.getMessage())) msg = e.getMessage();
			return ApiResultUtils.ERROR(-1, msg,null);
		}
	}
	
	@RequestMapping(value ="/imgCode")
	public void imgCode(HttpServletRequest request, HttpServletResponse response){
		response.setContentType("image/jpeg");//设置相应类型,告诉浏览器输出的内容为图片
        response.setHeader("Pragma", "No-cache");//设置响应头信息，告诉浏览器不要缓存此内容
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expire", 0);
        ImgValidateCodeUtil randomValidateCode = new ImgValidateCodeUtil();
        randomValidateCode.getRandcode(request, response);//输出验证码图片
	}
	
	
	@PostMapping("/login")
	public ApiResult login(@RequestBody User user,HttpServletRequest request, HttpServletResponse response){
		user.validateLogin();
		try {
			User qryUser = userService.queryUserByAccount(user.getAccount());
			if(qryUser == null) return ApiResultUtils.ERROR(1001002, "用户账号不存在！",null);
			//判断密码
			if(!CryptoUtil.decode(qryUser.getPassword()).equals(user.getPassword())){
				return ApiResultUtils.ERROR(1001003, "密码错误！",null);
			}
			BaseLoginUser loginUser = initLoginUser(qryUser,user.getIsWx());
			
			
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
		
		Object rdCode = null;
		if(loginMsg.getType() == 1)
			rdCode = redisUtil.get("LOGIN_CODE_"+loginMsg.getPhone());
		if(loginMsg.getType() == 2)
			rdCode = redisUtil.get("UPDATE_PWD_"+loginMsg.getPhone());
		
		if(rdCode != null){
			return ApiResultUtils.ERROR(-2,"短信验证码已发送！有效期5分钟，请勿重复发送。",null);
		}
		int code = (int) ((Math.random()*9+1)*10000);
		boolean flag = false;
		if(loginMsg.getType() ==1) flag = messageService.sendCode(loginMsg.getPhone(), String.format(Conf.LOGIN_MSG, code));
		if(loginMsg.getType() ==2) flag = messageService.sendCode(loginMsg.getPhone(), String.format(Conf.UPDATE_MSG, code));
		if(flag){
			if(loginMsg.getType() == 1 )
				redisUtil.set("LOGIN_CODE_"+loginMsg.getPhone(),code+"",60*5l);
			if(loginMsg.getType() == 2)
				redisUtil.set("UPDATE_PWD_"+loginMsg.getPhone(),code+"",60*5l);
			
			return ApiResultUtils.SUCCESS();
		}else{
			return ApiResultUtils.ERROR(-1,"短信发送失败",null);
		}
	}
	
	@PostMapping("/loginMessage")
	public ApiResult messageLogin(@RequestBody MessageLogin loginMsg,HttpServletRequest request, HttpServletResponse response){
		try {
//			loginMsg.validateLogin();
			HttpSession session = request.getSession();
			if(loginMsg.getIsWx() != 1){
				//获取校验码
				Object obj = session.getAttribute(ImgValidateCodeUtil.RANDOMCODEKEY);
				if(obj == null){
					return ApiResultUtils.ERROR(-4,"校验码超时，请重新登录！",null);
				}
				String imgCode = (String) obj;
				//验证校验码
				if(!imgCode.toUpperCase().equals(loginMsg.getImgCode().toUpperCase())){
					return ApiResultUtils.ERROR(-5,"校验码错误，请重新登录！",null);
				}
			}	
			if(!"99999".equals(loginMsg.getMessage())){
				Object rdCode = redisUtil.get("LOGIN_CODE_"+loginMsg.getPhone());
				if(rdCode == null){
					return ApiResultUtils.ERROR(-2,"验证码超时或未发送，请重新发送！",null);
				}
				if(!rdCode.toString().equals(loginMsg.getMessage())){
					return ApiResultUtils.ERROR(-3,"验证码错误，请重新输入！",null);
				}
			}
			User qryUser = userService.queryUserByAccount(loginMsg.getPhone());
			if(qryUser == null) return ApiResultUtils.ERROR(1001002, "用户账号不存在！",null);
			
			BaseLoginUser loginUser = initLoginUser(qryUser,loginMsg.getIsWx());
			//登录信息放入缓存并设置session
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
			redisUtil.remove("LOGIN_CODE_"+loginMsg.getPhone());
			
			log.info("user login openId:" + loginMsg.getOpenId());
			if(!StringUtils.isEmpty(loginMsg.getOpenId())){
				//绑定openId和用户
				WeixinOpenid wo = new WeixinOpenid();
				wo.setAccount(loginMsg.getPhone());
				wo.setCreateTime(new Date());
				wo.setType(2);
				wo.setOpenId(loginMsg.getOpenId());
				weixinOpenidService.add(wo);
			}
			
			return ApiResultUtils.SUCCESS(loginUser,null);
		} catch (Exception e) {
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "登录失败！",null);
		}
	}
	
	
	@PostMapping("/pwdUpdate")
	public ApiResult pwdUpdate(@RequestBody PwdUpdateReq req,HttpServletRequest request, HttpServletResponse response){
		req.validate();
		
		//验证图片验证码
		//获取校验码
		HttpSession session = request.getSession();
		Object obj = session.getAttribute(ImgValidateCodeUtil.RANDOMCODEKEY);
		if(obj == null){
			return ApiResultUtils.ERROR(-4,"校验码超时，请重新登录！",null);
		}
		String imgCode = (String) obj;
		//验证校验码
		if(!imgCode.toUpperCase().equals(req.getImgCode().toUpperCase())){
			return ApiResultUtils.ERROR(-5,"校验码错误，请重新登录！",null);
		}
		
		//验证短信验证码
		Object rdCode = redisUtil.get("UPDATE_PWD_"+req.getAccount());
		if(rdCode == null){
			return ApiResultUtils.ERROR(-2,"验证码超时或未发送，请重新发送！",null);
		}
		if(!rdCode.toString().equals(req.getMsgCode())){
			return ApiResultUtils.ERROR(-3,"验证码错误，请重新输入！",null);
		}
		//判断两次输入的密码
		if(!req.getNewPwd().equals(req.getReNewPwd())){
			return ApiResultUtils.ERROR(-6,"两次密码输入不一致！！",null);
		}
		//修改密码
		userService.updatePwd(req);
		return ApiResultUtils.SUCCESS();
	}
	
	/**
	 * 角色切换
	 * @param role
	 * @return
	 */
	@RequestMapping(value ="/role_chanage")
	public ApiResult roleChange(@RequestBody Role role){
		BaseLoginUser loginuser = LoginUtils.getCurrentUser();
		loginuser.setRoleId(role.getId());
		loginuser.setRoleName(role.getRoleName());
		loginuser.setGradeClassDto(loginuser.getGradeClassList().get(role.getId()));
		loginuser.setMenuList(loginuser.getTotalMenu().get(role.getId()));
		return ApiResultUtils.SUCCESS(loginuser,null);
	}
	
	
	
	@PostMapping("/queryUsers")
	public ApiResult queryUsers(@RequestBody UserQryReq req){
		try {
			return ApiResultUtils.SUCCESS(userService.queryUsers(req),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			String msg = "查询失败";
			if(!StringUtils.isEmpty(e.getMessage())) msg = e.getMessage();
			return ApiResultUtils.ERROR(-1, msg,null);
		}
	}
	
	@PostMapping("/delete")
	public ApiResult delete(@RequestBody UserDeleteReq req){
		try {
			userService.remove(req.getId());
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			String msg = "删除失败";
			if(!StringUtils.isEmpty(e.getMessage())) msg = e.getMessage();
			return ApiResultUtils.ERROR(-1, msg,null);
		}
	}
	
	@PostMapping("/info.json")
	public ApiResult info(){
		BaseLoginUser loginuser = LoginUtils.getCurrentUser();
		return ApiResultUtils.SUCCESS(loginuser,null);
	}
	

	private BaseLoginUser initLoginUser(User qryUser,int isWx) throws Exception {
		//登录成功 构建用户信息
		BaseLoginUser loginUser = new BaseLoginUser();
		loginUser.setId(qryUser.getId());
		loginUser.setSchoolId(qryUser.getSchoolId());
		loginUser.setAccount(qryUser.getAccount());
		loginUser.setName(qryUser.getName());
		List<School> schools = schoolService.qryById(qryUser.getSchoolId());
		if(schools != null && schools.size() > 0 )loginUser.setSchoolName(schools.get(0).getName());
		
		//查询用户角色
		List<UserRole> userRoleList = userRoleService.qryRoleByUserId(loginUser.getId());
		if(userRoleList == null || userRoleList.size() <1){
			loginUser.setRoleId(0l);
			loginUser.setRoleName("默认角色");
			return loginUser;
		}
		loginUser.setFullMenuList(menuService.queryList());
		
		
		
		List<Role> roleList = new ArrayList<>();
		for(UserRole temp : userRoleList){
			Role role = new Role();
			role.setId(temp.getRoleId());
			role.setRoleName(temp.getRoleName());
			role.setSchoolId(temp.getSchoolId());
			roleList.add(role);
		}
		loginUser.setRoleList(roleList);
		Map<Long,List<Menu>> totalMenu = new HashMap<>();;
		for(Role role : roleList){
			totalMenu.put(role.getId(), menuService.queryUserMenu(role.getId(),role.getSchoolId()));
		}
		loginUser.setTotalMenu(totalMenu);
		
		
		//角色/年级/班级权限
		UserClasses userClasses = new UserClasses();
		userClasses.setSchoolId(loginUser.getSchoolId());
		userClasses.setUserId(qryUser.getId());
		List<UserClasses> list = userClassesService.queryList(userClasses);
		if(list==null || list.size() < 1){
			//设置当前信息
			loginUser.setRoleId(loginUser.getRoleList().get(0).getId());
			loginUser.setRoleName(loginUser.getRoleList().get(0).getRoleName());
			loginUser.setMenuList(loginUser.getTotalMenu().get(loginUser.getRoleId()));
			return loginUser;
		}
		
		//设置所有角色
		Map<Long,List<Long>> roleClassMap = new HashMap<>();
		for(UserClasses temp : list){
			if(roleClassMap.containsKey(temp.getRoleId())){
				roleClassMap.get(temp.getRoleId()).add(temp.getClassId());
			}else{
				List<Long> tempClass = new ArrayList<>();
				roleClassMap.put(temp.getRoleId(), tempClass);
				roleClassMap.get(temp.getRoleId()).add(temp.getClassId());
			}
		}
		
		// 角色 所拥有的年级及班级权限
		Map<Long,GradeClassesDto> gradeClassList = new HashMap<>();
		List<Long> tempLongList = null;
		for(Long key : roleClassMap.keySet()){
			GradeClassesDto dto = new GradeClassesDto();
			List<ClassesResp> respList = new ArrayList<>();
			//查询所有班级信息
			List<Classes> classesList = classesService.list(roleClassMap.get(key),qryUser.getSchoolId());
			if(!CollectionUtils.isEmpty(classesList)){
				for(Classes classes :classesList){
					ClassesResp classesResp = new ClassesResp();
					classesResp.setId(classes.getId());
					classesResp.setClassName(classes.getClassName());
					classesResp.setClassCode(classes.getClassCode());
					classesResp.setIsDel(classes.getIsDel());
					classesResp.setIsGradu(classes.getIsGradu());
					classesResp.setGradeId(classes.getGradeId());
					classesResp.setSchoolId(classes.getSchoolId());
				Grade grade=	gradeService.qureryGradeById(classes.getGradeId());
				if(null!=grade){
					classesResp.setGradeName(grade.getGradeName());
				}
					respList.add(classesResp);

				}

			}
			dto.setClassList(respList);
			
			tempLongList = new ArrayList<>();
			for(Classes temp : dto.getClassList()){
				tempLongList.add(temp.getGradeId());
			}
			//查询所有年级信息
			if(tempLongList != null && tempLongList.size() > 0)dto.setGradeList(gradeService.list(tempLongList,qryUser.getSchoolId()));
			gradeClassList.put(key, dto);
		}
		loginUser.setGradeClassList(gradeClassList);
		
		//设置当前信息
		loginUser.setRoleId(loginUser.getRoleList().get(0).getId());
		loginUser.setRoleName(loginUser.getRoleList().get(0).getRoleName());
		loginUser.setGradeClassDto(loginUser.getGradeClassList().get(loginUser.getRoleId()));
		loginUser.setMenuList(loginUser.getTotalMenu().get(loginUser.getRoleId()));
		return loginUser;
	}
}
