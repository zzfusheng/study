package com.bjy.study.service.impl;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.Conf;
import com.bjy.study.dao.ClassesMapper;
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
import com.bjy.study.model.ClassesExample;
import com.bjy.study.model.Grade;
import com.bjy.study.model.GradeClassMap;
import com.bjy.study.model.GradeExample;
import com.bjy.study.model.Menu;
import com.bjy.study.model.Role;
import com.bjy.study.model.RoleMenu;
import com.bjy.study.model.User;
import com.bjy.study.model.UserClassMap;
import com.bjy.study.model.UserClasses;
import com.bjy.study.model.UserRole;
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
	private ClassesMapper classesMapper;
	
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
		//user.setPassword(CryptoUtil.encode(randomPwd));
        user.setPassword(CryptoUtil.encode("202020"));
		userDao.insert(user);
		
		
		Map<Long,Object> roleMap = new HashMap<>();
		List<UserRole> userRoleList = new ArrayList<>();
		List<UserClasses> list = new ArrayList<>();
		for(UserRegistRoleDto temp : req.getUserRoleList()){
			if(temp.getUpdateList() != null && temp.getUpdateList().size() > 0){
				for(GradeClassesUpdateReq dto : temp.getUpdateList()){
					UserClasses userClasses = new UserClasses();
					userClasses.setClassId(dto.getClassesId());
					userClasses.setIsGradu(0);
					userClasses.setRoleId(temp.getRoleId());
					userClasses.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
					userClasses.setUserId(user.getId());
					list.add(userClasses);
				}
			}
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
		
		//设置用户与角色关系
		userRoleService.insertBatch(userRoleList);
		// 设置用户与角色班级关系 
		if(list != null && list.size() > 0)userClassessService.insertBatch(list);
		
		//发送注册成功短信
		//messageService.sendCode(req.getPhone(), String.format(Conf.REGIST_MSG, randomPwd));
		
		return ApiResultUtils.SUCCESS();
	}

	@Override
	public Collection<UserRoleClassRsp> queryUsers(UserQryReq req) { 
		Map<String,UserRoleClassRsp> rspList = new HashMap<>();
		List<UserClassMap>  queryList = userDao.queryUsers(LoginUtils.getCurrentUser().getSchoolId(),req.getName());
		for(UserClassMap temp : queryList){
			if(rspList.containsKey(temp.getAccount())){
				rspList.get(temp.getAccount()).setRoleName(rspList.get(temp.getAccount()).getRoleName()+","+temp.getRoleName());
				rspList.get(temp.getAccount()).getRoleNameList().add(temp.getRoleName());
			}else{
				UserRoleClassRsp rsp = new UserRoleClassRsp();
				rsp.setAccount(temp.getAccount());
				rsp.setId(temp.getId());
				rsp.setName(temp.getName());
				rsp.setRoleName(temp.getRoleName());
				Set<String> roleNameList = new HashSet<>();
				roleNameList.add(temp.getRoleName());
				rsp.setRoleNameList(roleNameList);
				rspList.put(temp.getAccount(), rsp);
			}
		}
		return rspList.values();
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
		//删除用户角色表
		userRoleService.delelteByUserId(id);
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
		//user.setPassword(CryptoUtil.encode(pg.generateRandomPassword()));
        user.setPassword(CryptoUtil.encode("202020"));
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
		//messageService.sendCode(req.getPhone(), String.format(Conf.REGIST_MSG, CryptoUtil.decode(user.getPassword())));
		return ApiResultUtils.SUCCESS();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult update(UserRegistReq req) {
		
		// 2   初始化用户
		User qryUser = userDao.queryByAccount(req.getPhone());
		if(qryUser != null && qryUser.getId().intValue() != req.getId().intValue()){
			return ApiResultUtils.ERROR(-1, "该号码已存在，不能进行修改。", null);
		}
		userDao.updateUser(req.getName(),req.getPhone(),req.getId(),LoginUtils.getCurrentUser().getSchoolId());
		//删除
		userClassessService.delete(req.getId(), LoginUtils.getCurrentUser().getSchoolId());
		userRoleService.delelte(req.getId());
		// 设置用户与角色班级关系 
		Map<Long,Object> roleMap = new HashMap<>();
		List<UserRole> userRoleList = new ArrayList<>();
		List<UserClasses> list = new ArrayList<>();
		for(UserRegistRoleDto temp : req.getUserRoleList()){
			if(temp.getUpdateList() != null && temp.getUpdateList().size() >0){
				for(GradeClassesUpdateReq dto : temp.getUpdateList()){
					UserClasses userClasses = new UserClasses();
					userClasses.setClassId(dto.getClassesId());
					userClasses.setIsGradu(0);
					userClasses.setRoleId(temp.getRoleId());
					userClasses.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
					userClasses.setUserId(req.getId());
					list.add(userClasses);
				}
			}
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
		UserClassesRsp rsp = new UserClassesRsp();
		rsp.setUser(user);
		//用户角色 及 用户班级关系
		List<UserRole> userRoleList = userRoleService.qryRoleByUserId(user.getId());
		//获取年级
		GradeExample example = new GradeExample();
		GradeExample.Criteria gradeCri = example.createCriteria();
		gradeCri.andSchoolIdEqualTo(user.getSchoolId());
		List<Grade> gradeList = gradeMapper.selectByExample(example);
		Map<Long,Grade> gradeMap = gradeList.stream().collect(Collectors.toMap( e -> e.getId(), e -> e));
		//获取班级
		ClassesExample classesExample = new ClassesExample();
		ClassesExample.Criteria classCri = classesExample.createCriteria();
		classCri.andSchoolIdEqualTo(user.getSchoolId());
		classCri.andIsGraduEqualTo(0);
		classCri.andIsDelEqualTo(0);
		List<Classes> classesList = classesMapper.selectByExample(classesExample);
		Map<Long,Classes> classesMap = classesList.stream().collect(Collectors.toMap(e -> e.getId(), e -> e));
		//获取未毕业班级
		//查询用户 班级信息
		UserClasses userClass = new UserClasses();
		userClass.setUserId(user.getId());
		userClass.setSchoolId(user.getSchoolId());
		List<UserClasses> userClassList = userClassessService.queryList(userClass);
		List<RoleGradeClassesDto> detail= new ArrayList<>();
		//设置角色
		for(UserRole temp : userRoleList){
			RoleGradeClassesDto dto = new RoleGradeClassesDto();
			dto.setRoleId(temp.getRoleId());
			dto.setRoleName(temp.getRoleName());
			detail.add(dto);
		}
		Map<Long,RoleGradeClassesDto> roleGradeMap = detail.stream().collect(Collectors.toMap(e -> e.getRoleId(), e -> e));
		
		for(UserClasses temp : userClassList){
			temp.setClassName(classesMap.get(temp.getClassId()) != null ? classesMap.get(temp.getClassId()).getClassName() : "");
			temp.setGradeId(classesMap.get(temp.getClassId()) != null ? classesMap.get(temp.getClassId()).getGradeId() : null);
			temp.setGradeName(temp.getGradeId() == null ? null : (gradeMap.get(temp.getGradeId()) == null ? null : gradeMap.get(temp.getGradeId()).getGradeName()));
			RoleGradeClassesDto rgcDto = roleGradeMap.get(temp.getRoleId());
			if(rgcDto != null){
				if(rgcDto.getDetailList() == null){
					List<GradeClassesForUserRsp> gradecList = new ArrayList<>();
					GradeClassesForUserRsp gcfurTemp = new GradeClassesForUserRsp();
					gcfurTemp.setGradeId(temp.getGradeId());
					gcfurTemp.setGradeName(temp.getGradeName());
					gcfurTemp.setKey(temp.getGradeName());
					gcfurTemp.setLabel(temp.getGradeName());
					List<GradeClassesForUserDto> children = new ArrayList<>();
					GradeClassesForUserDto childrenTemp = new GradeClassesForUserDto();
					childrenTemp.setClassId(temp.getClassId());
					childrenTemp.setClassName(temp.getClassName());
					childrenTemp.setGradeId(temp.getGradeId());
					childrenTemp.setGradeName(temp.getGradeName());
					childrenTemp.setKey(temp.getGradeName()+"_"+temp.getClassName());
					childrenTemp.setLabel(temp.getClassName());
					children.add(childrenTemp);
					gcfurTemp.setChildren(children);
					gradecList.add(gcfurTemp);
					rgcDto.setDetailList(gradecList);
				}else{
					boolean flag = false;
					List<GradeClassesForUserRsp> respList = rgcDto.getDetailList().stream().collect(Collectors.collectingAndThen(Collectors.toCollection(
							()->new TreeSet<>(Comparator.comparing(GradeClassesForUserRsp::getGradeId))
					),ArrayList::new));
					Map<Long,GradeClassesForUserRsp> rspMap=respList.stream().collect(Collectors.toMap(a->a.getGradeId(),a->a));
					GradeClassesForUserRsp grdeTemp =	rspMap.get(temp.getGradeId());
					if(null!=grdeTemp){
						flag = true;
						GradeClassesForUserDto childrenTemp = new GradeClassesForUserDto();
						childrenTemp.setClassId(temp.getClassId());
						childrenTemp.setClassName(temp.getClassName());
						childrenTemp.setGradeId(temp.getGradeId());
						childrenTemp.setGradeName(temp.getGradeName());
						childrenTemp.setKey(temp.getGradeName()+"_"+temp.getClassName());
						childrenTemp.setLabel(temp.getClassName());
						grdeTemp.getChildren().add(childrenTemp);
						rgcDto.getDetailList().add(grdeTemp);
					}
//					for(GradeClassesForUserRsp grdeTemp : rgcDto.getDetailList()){
//						if(grdeTemp.getGradeId() == temp.getGradeId()){
//							flag = true;
//							GradeClassesForUserDto childrenTemp = new GradeClassesForUserDto();
//							childrenTemp.setClassId(temp.getClassId());
//							childrenTemp.setClassName(temp.getClassName());
//							childrenTemp.setGradeId(temp.getGradeId());
//							childrenTemp.setGradeName(temp.getGradeName());
//							childrenTemp.setKey(temp.getGradeName()+"_"+temp.getClassName());
//							childrenTemp.setLabel(temp.getClassName());
//							grdeTemp.getChildren().add(childrenTemp);
//							rgcDto.getDetailList().add(grdeTemp);
//							break;
//						}
//					}
					if(flag == false){
						GradeClassesForUserRsp gcfurTemp = new GradeClassesForUserRsp();
						rgcDto.getDetailList().add(gcfurTemp);
						gcfurTemp.setGradeId(temp.getGradeId());
						gcfurTemp.setGradeName(temp.getGradeName());
						gcfurTemp.setKey(temp.getGradeName());
						gcfurTemp.setLabel(temp.getGradeName());
						List<GradeClassesForUserDto> children = new ArrayList<>();
						GradeClassesForUserDto childrenTemp = new GradeClassesForUserDto();
						childrenTemp.setClassId(temp.getClassId());
						childrenTemp.setClassName(temp.getClassName());
						childrenTemp.setGradeId(temp.getGradeId());
						childrenTemp.setGradeName(temp.getGradeName());
						childrenTemp.setKey(temp.getGradeName()+"_"+temp.getClassName());
						childrenTemp.setLabel(temp.getClassName());
						children.add(childrenTemp);
						gcfurTemp.setChildren(children);
						rgcDto.getDetailList().add(gcfurTemp);
					}
				}
			}
		}
		rsp.setDetail(new ArrayList<>());
		if(roleGradeMap != null && roleGradeMap.size() >0)rsp.getDetail().addAll(roleGradeMap.values());
		return ApiResultUtils.SUCCESS(rsp, null);
	} 

}
