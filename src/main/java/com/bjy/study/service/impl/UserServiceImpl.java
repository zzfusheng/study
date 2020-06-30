package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.Conf;
import com.bjy.study.dao.GradeMapper;
import com.bjy.study.dao.RoleMenuMapper;
import com.bjy.study.dao.UserDao;
import com.bjy.study.dto.req.GradeClassesUpdateReq;
import com.bjy.study.dto.req.OpenAccountReq;
import com.bjy.study.dto.req.PwdUpdateReq;
import com.bjy.study.dto.req.UserQryReq;
import com.bjy.study.dto.req.UserRegistReq;
import com.bjy.study.dto.req.UserRegistRoleDto;
import com.bjy.study.dto.rsp.GradeClassesForUserDto;
import com.bjy.study.dto.rsp.GradeClassesForUserRsp;
import com.bjy.study.dto.rsp.RoleGradeClassesDto;
import com.bjy.study.dto.rsp.UserClassesRsp;
import com.bjy.study.dto.rsp.UserRoleClassRsp;
import com.bjy.study.model.Classes;
import com.bjy.study.model.Grade;
import com.bjy.study.model.GradeClassMap;
import com.bjy.study.model.Menu;
import com.bjy.study.model.Role;
import com.bjy.study.model.RoleMenu;
import com.bjy.study.model.User;
import com.bjy.study.model.UserClassMap;
import com.bjy.study.model.UserClasses;
import com.bjy.study.model.UserRole;
import com.bjy.study.service.ClassesService;
import com.bjy.study.service.MenuService;
import com.bjy.study.service.MessageService;
import com.bjy.study.service.RoleService;
import com.bjy.study.service.SchoolService;
import com.bjy.study.service.UserClassesService;
import com.bjy.study.service.UserRoleService;
import com.bjy.study.service.UserService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.CryptoUtil;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.PasswordGenerator;
import org.springframework.util.CollectionUtils;

@Service
public class UserServiceImpl implements UserService {
	
	@Autowired
	private UserDao userDao;
	
	@Autowired
	private MessageService messageService;
	
	@Autowired
	private UserClassesService userClassessService;
	
	@Autowired
	private SchoolService schoolService;
	
	@Autowired
	private MenuService menuService;
	
	@Autowired
	private RoleService roleService;
	
	@Autowired
	private RoleMenuMapper roleMenuMapper;
	
	@Autowired
	private GradeMapper gradeMapper;
	
	@Autowired
	private UserRoleService userRoleService;

	@Override
	public User queryUserByAccount(String account) throws Exception {
		return userDao.queryByAccount(account);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult regist(UserRegistReq req) throws Exception {
		req.validate();
		if(!isMobile(req.getPhone())){
			return ApiResultUtils.ERROR(1001004, "手机号码不规范。",null);
		}
		User qryUser = userDao.queryByAccount(req.getPhone());
		if(qryUser != null){
			return ApiResultUtils.ERROR(1001001, "账号已存在",null);
		}
		//用户增加
		User user = new User();
		user.setAccount(req.getPhone());
		user.setName(req.getName()); 
		user.setCreateTime(new Date());
		user.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		//生成 随机密码
		PasswordGenerator pg = new PasswordGenerator(8,1);
		String randomPwd = pg.generateRandomPassword();
		user.setPassword(CryptoUtil.encode(randomPwd));
		userDao.insert(user);
		
		
		Map<Long,Object> roleMap = new HashMap<>();
		List<UserRole> userRoleList = new ArrayList<>();
		List<UserClasses> list = new ArrayList<>();
		for(UserRegistRoleDto temp : req.getUserRoleList()){
			for(GradeClassesUpdateReq dto : temp.getUpdateList()){
				UserClasses userClasses = new UserClasses();
				userClasses.setClassId(dto.getClassesId());
				userClasses.setIsGradu(0);
				userClasses.setRoleId(temp.getRoleId());
				userClasses.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
				userClasses.setUserId(user.getId());
				list.add(userClasses);
				
				if(roleMap.containsKey(temp.getRoleId())){
					continue;
				}
				roleMap.put(temp.getRoleId(), null);
				UserRole userRole = new UserRole();
				userRole.setRoleId(temp.getRoleId());
				userRole.setRoleName(temp.getRoleName());
				userRole.setUserId(user.getId());
				userRole.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
				userRoleList.add(userRole);
			}
			
		}
		
		//设置用户与角色关系
		userRoleService.insertBatch(userRoleList);
		// 设置用户与角色班级关系 
		userClassessService.insertBatch(list);
		
		//发送注册成功短信
		messageService.sendCode(req.getPhone(), String.format(Conf.REGIST_MSG, randomPwd));
		
		return ApiResultUtils.SUCCESS();
	}

	@Override
	public Collection<UserRoleClassRsp> queryUsers(UserQryReq req) {
		Map<Long,UserRoleClassRsp> result = new HashMap<>();
		List<UserClassMap> qryList = userDao.queryUsers(LoginUtils.getCurrentUser().getSchoolId(),req.getName());
		for(UserClassMap temp : qryList){
			if(result.containsKey(temp.getId())){
				result.get(temp.getId()).getClassNameList().add(temp.getClassName());
				result.get(temp.getId()).getRoleNameList().add(temp.getRoleName());
			}else{
				UserRoleClassRsp rsp = new UserRoleClassRsp();
				BeanUtils.copyProperties(temp, rsp);
				Set<String> classNameList = new HashSet<String>();
				classNameList.add(rsp.getClassName());
				rsp.setClassNameList(classNameList);
				Set<String> roleNameList = new HashSet<String>();
				roleNameList.add(rsp.getRoleName());
				rsp.setRoleNameList(roleNameList);
				result.put(rsp.getId(), rsp);
			}
		}
		for(UserRoleClassRsp temp : result.values()){
			temp.setRoleName(String.join(",", temp.getRoleNameList()));
			temp.setClassName(String.join(",", temp.getClassNameList()));
		}
		return result.values();
	}

	@Override
	public List<GradeClassMap> queryClassIds(Long userId) {
		return userDao.queryClassIdsByUserId(userId);
	}

	@Override
	public boolean updatePwd(PwdUpdateReq req) {
		User user = userDao.queryByAccount(req.getAccount());
		if(user == null) 
			return false;
		int flag = userDao.updatePwd(req.getAccount(),CryptoUtil.encode(req.getNewPwd()));
		if(flag ==1) 
			return true;
		else 
			return false;
	}
	
	
	/** 
     * 手机号验证 
     *  
     * @param  str 
     * @return 验证通过返回true 
     */  
    private boolean isMobile(String str) {   
        Pattern p = null;  
        Matcher m = null;  
        boolean b = false;   
        p = Pattern.compile("^[1][3,4,5,6,7,8,9][0-9]{9}$"); // 验证手机号  
        m = p.matcher(str);  
        b = m.matches();   
        return b;  
    }

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void remove(Long id) {
		Long schoolId= LoginUtils.getCurrentUser().getSchoolId();
		//删除用户表 
		userDao.delete(id,schoolId);
		//删除用户关联表
		userClassessService.delete(id, schoolId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult openAccount(OpenAccountReq req) throws Exception {
		// 1 初始化学校信息
		schoolService.insert(req.getSchool());
		// 2   初始化用户
		User qryUser = userDao.queryByAccount(req.getPhone());
		if(qryUser != null){
			return ApiResultUtils.ERROR(1008001, "账号已存在",null);
		}
		User user = new User();
		user.setAccount(req.getPhone());
		user.setName(req.getName());
		user.setCreateTime(new Date());
		user.setSchoolId(req.getSchool().getId());
		PasswordGenerator pg = new PasswordGenerator(8,1);
		user.setPassword(CryptoUtil.encode(pg.generateRandomPassword()));
		userDao.insert(user);
		// 3 初始化系统管理员角色
		Role role = new Role();
		role.setSchoolId(req.getSchool().getId());
		role.setMsg("系统初始化");
		role.setRoleName("系统管理员");
		roleService.add(role);
		// 4  初始化菜单
		List<Menu> menuList = menuService.queryList();
		List<RoleMenu> rmList = new ArrayList<>();
		for(Menu temp : menuList){
			RoleMenu rm = new RoleMenu();
			rm.setMenuId(temp.getId());
			rm.setRoleId(role.getId());
			rm.setSchoolId(req.getSchool().getId());
			rmList.add(rm);
		}
		roleMenuMapper.insertBatch(rmList);
		// 5初始化年级信息
		// 1 小学六年制   2 初中三年制  3 高中三年制  4 小学初中九年制  
		List<Grade> gradeList = new ArrayList<>();
		if(req.getGrageType().intValue() == 1 || req.getGrageType().intValue() == 4){
				Grade grade1 = new Grade();
				grade1.setSchoolId(req.getSchool().getId());
				grade1.setGradeId(1);
				grade1.setGradeName("一年级");
				gradeList.add(grade1);
				
				Grade grade2 = new Grade();
				grade2.setSchoolId(req.getSchool().getId());
				grade2.setGradeId(2);
				grade2.setGradeName("二年级");
				gradeList.add(grade2);
				
				Grade grade3 = new Grade();
				grade3.setSchoolId(req.getSchool().getId());
				grade3.setGradeId(3);
				grade3.setGradeName("三年级");
				gradeList.add(grade3);
				
				Grade grade4 = new Grade();
				grade4.setSchoolId(req.getSchool().getId());
				grade4.setGradeId(4);
				grade4.setGradeName("四年级");
				gradeList.add(grade4);
				
				Grade grade5 = new Grade();
				grade5.setSchoolId(req.getSchool().getId());
				grade5.setGradeId(5);
				grade5.setGradeName("五年级");
				gradeList.add(grade5);
				
				Grade grade6 = new Grade();
				grade6.setSchoolId(req.getSchool().getId());
				grade6.setGradeId(6);
				grade6.setGradeName("六年级");
				gradeList.add(grade6);
		}
		if(req.getGrageType().intValue() == 2 || req.getGrageType().intValue() == 4){
			Grade grade1 = new Grade();
			grade1.setSchoolId(req.getSchool().getId());
			grade1.setGradeId(7);
			grade1.setGradeName("初一年级");
			gradeList.add(grade1);
			
			Grade grade2 = new Grade();
			grade2.setSchoolId(req.getSchool().getId());
			grade2.setGradeId(8);
			grade2.setGradeName("初二年级");
			gradeList.add(grade2);
			
			Grade grade3 = new Grade();
			grade3.setSchoolId(req.getSchool().getId());
			grade3.setGradeId(9);
			grade3.setGradeName("初三年级");
			gradeList.add(grade3);
		}
		if(req.getGrageType().intValue() == 3){
			Grade grade1 = new Grade();
			grade1.setSchoolId(req.getSchool().getId());
			grade1.setGradeId(10);
			grade1.setGradeName("高一年级");
			gradeList.add(grade1);
			
			Grade grade2 = new Grade();
			grade2.setSchoolId(req.getSchool().getId());
			grade2.setGradeId(11);
			grade2.setGradeName("高二年级");
			gradeList.add(grade2);
			
			Grade grade3 = new Grade();
			grade3.setSchoolId(req.getSchool().getId());
			grade3.setGradeId(12);
			grade3.setGradeName("高三年级");
			gradeList.add(grade3);
		}
		
		gradeMapper.insertBatch(gradeList);
		//设置用户与角色关系
		List<UserRole> userRoleList = new ArrayList<>();
		UserRole userRole = new UserRole();
		userRole.setRoleId(role.getId());
		userRole.setRoleName(role.getRoleName());
		userRole.setUserId(user.getId());
		userRole.setSchoolId(req.getSchool().getId());
		userRoleList.add(userRole);
		userRoleService.insertBatch(userRoleList);
		
		// 发送系统管理员账号信息
		messageService.sendCode(req.getPhone(), String.format(Conf.REGIST_MSG, CryptoUtil.decode(user.getPassword())));
		return ApiResultUtils.SUCCESS();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult update(UserRegistReq req) {
		userDao.updateUser(req.getName(),req.getPhone(),req.getId(),LoginUtils.getCurrentUser().getSchoolId());
		//删除
		userClassessService.delete(req.getId(), LoginUtils.getCurrentUser().getSchoolId());
		userRoleService.delelte(req.getId());
		// 设置用户与角色班级关系 
		Map<Long,Object> roleMap = new HashMap<>();
		List<UserRole> userRoleList = new ArrayList<>();
		List<UserClasses> list = new ArrayList<>();
		for(UserRegistRoleDto temp : req.getUserRoleList()){
			for(GradeClassesUpdateReq dto : temp.getUpdateList()){
				UserClasses userClasses = new UserClasses();
				userClasses.setClassId(dto.getClassesId());
				userClasses.setIsGradu(0);
				userClasses.setRoleId(temp.getRoleId());
				userClasses.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
				userClasses.setUserId(req.getId());
				list.add(userClasses);
				
				if(roleMap.containsKey(temp.getRoleId())){
					continue;
				}
				roleMap.put(temp.getRoleId(), null);
				
				UserRole userRole = new UserRole();
				userRole.setRoleId(temp.getRoleId());
				userRole.setRoleName(temp.getRoleName());
				userRole.setUserId(req.getId());
				userRole.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
				userRoleList.add(userRole);
			}
			
		}
		if(!CollectionUtils.isEmpty(userRoleList)){
			userRoleService.insertBatch(userRoleList);
		}
		if(!CollectionUtils.isEmpty(list)){
			userClassessService.insertBatch(list);
		}

		
		return ApiResultUtils.SUCCESS();
	}

	@Override
	public ApiResult qryUserById(String account) {
		User user = userDao.queryByAccount(account);
		if(user == null){
			return ApiResultUtils.SUCCESS();
		}
		UserClasses userCLasses = new UserClasses();
		userCLasses.setUserId(user.getId());
		userCLasses.setSchoolId(user.getSchoolId());
		List<UserRegistRoleDto> result = userClassessService.queryListByUser(userCLasses);
		
		Map<Long,RoleGradeClassesDto> detailMap = new HashMap<>();
		for(UserRegistRoleDto dto : result){
			if(detailMap.containsKey(dto.getRoleId())){
				RoleGradeClassesDto tempDto = detailMap.get(dto.getRoleId());
				List<GradeClassesForUserRsp> detailList = tempDto.getDetailList();
				boolean flag = true;
				for(GradeClassesForUserRsp tempUserRsp  : detailList){
					if(tempUserRsp.getGradeId().intValue() == dto.getGradeId().intValue()){
						flag = false;
						GradeClassesForUserDto child = new GradeClassesForUserDto();
						child.setClassId(dto.getClassesId());
						child.setClassName(dto.getClassesName());
						child.setGradeId(dto.getGradeId());
						child.setGradeName(dto.getGradeName());
						child.setKey(dto.getGradeName()+"_"+dto.getClassesName());
						child.setLabel(dto.getClassesName());
						tempUserRsp.getChildren().add(child);
						break;
					}
				}
				if(flag){
					GradeClassesForUserRsp gcr = new GradeClassesForUserRsp();
					gcr.setGradeId(dto.getGradeId());
					gcr.setGradeName(dto.getGradeName());
					gcr.setKey(dto.getGradeName());
					gcr.setLabel(dto.getGradeName());
					tempDto.getDetailList().add(gcr);
					
					List<GradeClassesForUserDto> children = new ArrayList<>();
					GradeClassesForUserDto child = new GradeClassesForUserDto();
					child.setClassId(dto.getClassesId());
					child.setClassName(dto.getClassesName());
					child.setGradeId(dto.getGradeId());
					child.setGradeName(dto.getGradeName());
					child.setKey(dto.getGradeName()+"_"+dto.getClassesName());
					child.setLabel(dto.getClassesName());
					children.add(child);
					gcr.setChildren(children);
					
				}
			}else{
				RoleGradeClassesDto rgcDto = new RoleGradeClassesDto();
				rgcDto.setRoleId(dto.getRoleId());
				rgcDto.setRoleName(dto.getRoleName());
				
				List<GradeClassesForUserRsp> detailList = new ArrayList<>();
				GradeClassesForUserRsp gcr = new GradeClassesForUserRsp();
				gcr.setGradeId(dto.getGradeId());
				gcr.setGradeName(dto.getGradeName());
				gcr.setKey(dto.getGradeName());
				gcr.setLabel(dto.getGradeName());
				detailList.add(gcr);
				List<GradeClassesForUserDto> children = new ArrayList<>();
				GradeClassesForUserDto child = new GradeClassesForUserDto();
				child.setClassId(dto.getClassesId());
				child.setClassName(dto.getClassesName());
				child.setGradeId(dto.getGradeId());
				child.setGradeName(dto.getGradeName());
				child.setKey(dto.getGradeName()+"_"+dto.getClassesName());
				child.setLabel(dto.getClassesName());
				children.add(child);
				gcr.setChildren(children);
				rgcDto.setDetailList(detailList);
				detailMap.put(rgcDto.getRoleId(), rgcDto);
			}
		}
		UserClassesRsp rsp = new UserClassesRsp();
		rsp.setUser(user);
		List<RoleGradeClassesDto> finalResult = new ArrayList<>();
		for(Long roleId : detailMap.keySet()){
			finalResult.add(detailMap.get(roleId));
		}
		rsp.setDetail(finalResult);
		return ApiResultUtils.SUCCESS(rsp, null);
	} 

}
