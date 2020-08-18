package com.bjy.study.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.bjy.study.dto.rsp.ClassesResp;
import com.bjy.study.model.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.Conf;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.dto.GradeClassesDto;
import com.bjy.study.dto.ParentLoginUser;
import com.bjy.study.dto.req.WxUserCodeReq;
import com.bjy.study.dto.rsp.StudentRsp;
import com.bjy.study.service.ClassesService;
import com.bjy.study.service.GradeService;
import com.bjy.study.service.MenuService;
import com.bjy.study.service.ParentService;
import com.bjy.study.service.SchoolService;
import com.bjy.study.service.UserClassesService;
import com.bjy.study.service.UserRoleService;
import com.bjy.study.service.UserService;
import com.bjy.study.service.WeixinOpenidService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.CryptoUtil;
import com.bjy.study.util.RedisUtil;
import com.bjy.study.util.WxBusinessUtils;

@RestController
@RequestMapping("/wx/business")
public class WxBusinessController {

	@Autowired
	private WxBusinessUtils wxBusinessUtils;
	
	@Autowired
	private WeixinOpenidService weixinOpenidService;
	
	@Autowired
	private ParentService parentService;
	
	@Autowired
	private RedisUtil redisUtil;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private SchoolService schoolService;
	
	@Autowired
	private UserRoleService userRoleService;
	
	@Autowired
	private UserClassesService userClassesService;
	
	@Autowired
	private ClassesService classesService;
	
	@Autowired
	private GradeService gradeService;
	
	@Autowired
	private MenuService menuService;
	
	
	/**
	 * 获取微信前端用户的code
	 * @return
	 */
	@PostMapping("/getOpenId")
	public ApiResult getOpenId(@RequestBody WxUserCodeReq req){
		if(StringUtils.isEmpty(req.getCode()) || req.getType() ==0)
			return ApiResultUtils.ERROR(-1, "参数缺失", null);
		
		String openId = wxBusinessUtils.getOpenIdByCode(req.getCode());
		return ApiResultUtils.SUCCESS(openId, null);
	}
	
	
	/**
	 * 获取微信前端用户的code
	 * @return
	 */
	@PostMapping("/code")
	public ApiResult code(@RequestBody WxUserCodeReq req,HttpServletRequest request, HttpServletResponse response){
		if(StringUtils.isEmpty(req.getCode()) || req.getType() ==0)
			return ApiResultUtils.ERROR(-99001, "参数缺失", null);
		
		String openId = wxBusinessUtils.getOpenIdByCode(req.getCode());
		if(openId == null){
			return ApiResultUtils.ERROR(-99002, "openId获取失败", null);
		}
		WeixinOpenid  wxReq = new WeixinOpenid();
		wxReq.setOpenId(openId);
		wxReq.setType(req.getType());
		WeixinOpenid result = weixinOpenidService.queryDetail(wxReq);
		if(result != null){
			if(result.getType() ==1){//家长
				//家长信息自动登录
				Parent parent = parentService.queryParentByPhone(result.getAccount());
				if(parent == null)
					return ApiResultUtils.ERROR(-99003,"家长信息不存在，请重新输入。",null);
				
				ParentLoginUser loginUser = new ParentLoginUser();
				loginUser.setParent(parent);
				//关联学生信息
				List<StudentRsp> studentList = parentService.queryStudentsByParentAccount(result.getAccount());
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
				redisUtil.remove("PARENT_LOGIN_CODE_"+result.getAccount());
				return ApiResultUtils.SUCCESS(loginUser,null);
			}else if(result.getType() ==2){//老师
				try{
					//老师信息
					User qryUser = userService.queryUserByAccount(result.getAccount());
					if(qryUser == null) return ApiResultUtils.ERROR(1001002, "用户账号不存在！",null);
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
					return ApiResultUtils.ERROR(-99001, "登录失败！",null);
				}
			}else{
				return ApiResultUtils.ERROR(-99003, "未认证过，请先登录", null);
			}
		}else{
			return ApiResultUtils.ERROR(-99009, openId, null);
		}
	}
	
	private BaseLoginUser initLoginUser(User qryUser) throws Exception {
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
			dto.setGradeList(gradeService.list(tempLongList,qryUser.getSchoolId()));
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
